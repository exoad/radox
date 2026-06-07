package net.exoad.radox.desktop

import net.exoad.radox.engine.catalog.PartCatalog
import net.exoad.radox.engine.model.GameSnapshot
import net.exoad.radox.engine.model.GameState
import net.exoad.radox.engine.save.SaveCodec
import net.exoad.radox.engine.simulation.ReactorActions
import net.exoad.radox.engine.simulation.TickEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.launch
import kotlinx.coroutines.swing.Swing
import kotlinx.coroutines.withContext
import org.jetbrains.skiko.SkiaLayer
import java.awt.event.MouseEvent
import java.awt.event.MouseListener
import java.awt.event.MouseMotionListener
import java.util.concurrent.Executors
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

class GameController(
    private val state: GameState,
    private val skiaLayer: SkiaLayer,
) {
    var selectedPartId: String = PartCatalog.unlockedPartIds().first()
        private set

    @Volatile
    var renderWidth: Float = 1024f

    @Volatile
    var renderHeight: Float = 768f

    @Volatile
    private var snapshot: GameSnapshot = buildSnapshot()

    @Volatile
    private var dirty: Boolean = true

    private var snapshotVersion: Long = 0
    private var statusMessage: String? = null
    private var statusExpiresAtMs: Long = 0
    private var hoverRow: Int = -1
    private var hoverCol: Int = -1

    private val stateLock = ReentrantLock()
    private val simDispatcher = Executors.newSingleThreadExecutor { r ->
        Thread(r, "radox-sim").apply { isDaemon = true }
    }.asCoroutineDispatcher()
    private val scope = CoroutineScope(SupervisorJob() + simDispatcher)
    private var loopJob: Job? = null
    private var saveJob: Job? = null
    private var animationJob: Job? = null

    val floatTexts = FloatTextSystem()
    val inputHandler = InputHandler(this, skiaLayer)

    fun currentSnapshot(): GameSnapshot = snapshot

    fun markDirty() {
        dirty = true
    }

    fun consumeDirty(): Boolean {
        val value = dirty
        dirty = false
        return value
    }

    private fun buildSnapshot(): GameSnapshot {
        val now = System.currentTimeMillis()
        val message = if (now < statusExpiresAtMs) statusMessage else null
        return state.snapshot(
            selectedPartId = selectedPartId,
            hoverRow = hoverRow,
            hoverCol = hoverCol,
            statusMessage = message,
            version = snapshotVersion,
        )
    }

    private fun publishSnapshot(changed: Boolean = true) {
        snapshot = buildSnapshot()
        if (changed) {
            dirty = true
            requestRedraw()
        }
    }

    private fun requestRedraw() {
        SwingUtilitiesInvoker.invokeLater {
            skiaLayer.needRedraw()
        }
    }

    fun selectPart(partId: String) {
        stateLock.withLock {
            selectedPartId = partId
            publishSnapshot()
        }
    }

    fun placePart(row: Int, col: Int): Boolean {
        return stateLock.withLock {
            val tile = state.tileAt(row, col)
            when {
                tile == null -> {
                    setStatus("Invalid cell")
                    false
                }
                tile.partId != null -> {
                    setStatus("Cell occupied")
                    false
                }
                else -> {
                    val runtime = PartCatalog.runtime(selectedPartId)
                    if (state.currentMoney < runtime.cost) {
                        setStatus("Not enough money")
                        false
                    } else {
                        val placed = ReactorActions.placePart(state, row, col, selectedPartId)
                        if (placed) {
                            snapshotVersion++
                            setStatus(null)
                        }
                        publishSnapshot(placed)
                        placed
                    }
                }
            }
        }
    }

    fun removePart(row: Int, col: Int): Boolean {
        return stateLock.withLock {
            val removed = ReactorActions.removePart(state, row, col)
            if (removed) {
                snapshotVersion++
                setStatus(null)
            } else {
                setStatus("Nothing to remove")
            }
            publishSnapshot(removed)
            removed
        }
    }

    fun updateHover(row: Int, col: Int) {
        if (hoverRow == row && hoverCol == col) return
        hoverRow = row
        hoverCol = col
        publishSnapshot()
    }

    fun clearHover() {
        if (hoverRow == -1 && hoverCol == -1) return
        hoverRow = -1
        hoverCol = -1
        publishSnapshot()
    }

    private fun setStatus(message: String?) {
        statusMessage = message
        statusExpiresAtMs = if (message != null) {
            System.currentTimeMillis() + 2000
        } else {
            0
        }
    }

    fun startGameLoop() {
        loopJob?.cancel()
        saveJob?.cancel()
        animationJob?.cancel()

        loopJob = scope.launch {
            var previous = snapshot
            while (isActive) {
                val tickEvents = stateLock.withLock {
                    if (statusMessage != null && System.currentTimeMillis() >= statusExpiresAtMs) {
                        setStatus(null)
                    }
                    val result = TickEngine.tick(state)
                    snapshotVersion++
                    publishSnapshot(changed = false)
                    val current = snapshot
                    val statsChanged = current.currentMoney != previous.currentMoney ||
                        current.currentPower != previous.currentPower ||
                        current.currentHeat != previous.currentHeat ||
                        current.statsPower != previous.statsPower ||
                        current.statusMessage != previous.statusMessage ||
                        tilesChanged(previous, current)
                    previous = current
                    result.events to statsChanged
                }
                val (events, statsChanged) = tickEvents
                if (events.isNotEmpty()) {
                    val nowNs = System.nanoTime()
                    withContext(Dispatchers.Swing) {
                        for (event in events) {
                            val rect = LayoutEngine.cellRect(
                                event.row,
                                event.col,
                                snapshot,
                                renderWidth,
                                renderHeight,
                            )
                            floatTexts.spawn(rect, event.power, event.heat, nowNs)
                        }
                        ensureAnimationLoop()
                    }
                }
                if (statsChanged || consumeDirty()) {
                    withContext(Dispatchers.Swing) {
                        skiaLayer.needRedraw()
                    }
                }
                delay(GameState.BASE_LOOP_WAIT_MS)
            }
        }

        saveJob = scope.launch {
            while (isActive) {
                delay(GameState.SAVE_INTERVAL_MS)
                stateLock.withLock {
                    SaveCodec.save(state)
                }
            }
        }
    }

    private fun ensureAnimationLoop() {
        if (animationJob?.isActive == true) return
        animationJob = CoroutineScope(Dispatchers.Swing).launch {
            while (isActive) {
                val nowNs = System.nanoTime()
                floatTexts.update(nowNs)
                skiaLayer.needRedraw()
                if (floatTexts.isEmpty()) break
                delay(16)
            }
        }
    }

    private fun tilesChanged(before: GameSnapshot, after: GameSnapshot): Boolean {
        for (row in 0 until after.rows) {
            for (col in 0 until after.cols) {
                val a = before.tileAt(row, col)
                val b = after.tileAt(row, col)
                if (a?.partId != b?.partId || a?.ticks != b?.ticks || a?.heatContained != b?.heatContained) {
                    return true
                }
            }
        }
        return false
    }

    fun shutdown() {
        stateLock.withLock {
            SaveCodec.save(state)
        }
        loopJob?.cancel()
        saveJob?.cancel()
        animationJob?.cancel()
        simDispatcher.close()
    }
}

private object SwingUtilitiesInvoker {
    fun invokeLater(block: () -> Unit) {
        javax.swing.SwingUtilities.invokeLater(block)
    }
}

class InputHandler(
    private val controller: GameController,
    private val skiaLayer: SkiaLayer,
) : MouseListener, MouseMotionListener {
    override fun mousePressed(event: MouseEvent) {
        handleClick(event)
    }

    override fun mouseClicked(event: MouseEvent) = Unit

    override fun mouseReleased(event: MouseEvent) = Unit
    override fun mouseEntered(event: MouseEvent) = Unit
    override fun mouseExited(event: MouseEvent) {
        controller.clearHover()
    }

    override fun mouseMoved(event: MouseEvent) {
        updateHover(event)
    }

    override fun mouseDragged(event: MouseEvent) {
        updateHover(event)
    }

    private fun handleClick(event: MouseEvent) {
        val point = LayoutEngine.toLogical(event.x.toFloat(), event.y.toFloat(), skiaLayer.contentScale)
        val snapshot = controller.currentSnapshot()

        LayoutEngine.partAt(point.x, point.y)?.let { partId ->
            controller.selectPart(partId)
            return
        }

        LayoutEngine.cellAt(point.x, point.y, snapshot, controller.renderWidth, controller.renderHeight)?.let { hit ->
            when (event.button) {
                MouseEvent.BUTTON3 -> controller.removePart(hit.row, hit.col)
                MouseEvent.BUTTON1 -> controller.placePart(hit.row, hit.col)
            }
        }
    }

    private fun updateHover(event: MouseEvent) {
        val point = LayoutEngine.toLogical(event.x.toFloat(), event.y.toFloat(), skiaLayer.contentScale)
        val snapshot = controller.currentSnapshot()
        val hit = LayoutEngine.cellAt(point.x, point.y, snapshot, controller.renderWidth, controller.renderHeight)
        if (hit != null) {
            controller.updateHover(hit.row, hit.col)
        } else {
            controller.clearHover()
        }
    }
}
