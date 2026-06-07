package net.exoad.radox.engine.model

import net.exoad.radox.engine.catalog.PartCatalog
import net.exoad.radox.engine.catalog.PartDefinition
import net.exoad.radox.engine.catalog.PartRuntime
import net.exoad.radox.engine.ecs.ReactorWorld

class GameState(
    val rows: Int = BASE_ROWS,
    val cols: Int = BASE_COLS,
) {
    val world: ReactorWorld = ReactorWorld(rows, cols)

    var currentMoney: Double
        get() = world.currentMoney
        set(value) { world.currentMoney = value }

    var currentHeat: Double
        get() = world.currentHeat
        set(value) { world.currentHeat = value }

    var currentPower: Double
        get() = world.currentPower
        set(value) { world.currentPower = value }

    var maxHeat: Double
        get() = world.maxHeat
        set(value) { world.maxHeat = value }

    var maxPower: Double
        get() = world.maxPower
        set(value) { world.maxPower = value }

    var statsPower: Double
        get() = world.statsPower
        set(value) { world.statsPower = value }

    var statsHeat: Double
        get() = world.statsHeat
        set(value) { world.statsHeat = value }

    var statsCash: Double
        get() = world.statsCash
        set(value) { world.statsCash = value }

    var autoSellMultiplier: Double
        get() = world.autoSellMultiplier
        set(value) { world.autoSellMultiplier = value }

    var hasMeltedDown: Boolean
        get() = world.hasMeltedDown
        set(value) { world.hasMeltedDown = value }

    fun tileAt(row: Int, col: Int): TileState? = world.tileView(row, col)

    fun setHeatContained(row: Int, col: Int, heat: Double) {
        if (row !in 0 until rows || col !in 0 until cols) return
        world.heatContained[world.index(row, col)] = heat
    }

    fun partRuntime(partId: String): PartRuntime? = runCatching { PartCatalog.runtime(partId) }.getOrNull()

    fun partDefinition(partId: String): PartDefinition? = PartCatalog.definition(partId)

    fun snapshot(
        selectedPartId: String?,
        hoverRow: Int = -1,
        hoverCol: Int = -1,
        statusMessage: String? = null,
        version: Long = 0,
    ): GameSnapshot {
        val affordable = PartCatalog.allPartIds()
            .filter { id -> currentMoney >= PartCatalog.runtime(id).cost }
            .toSet()

        val grid = Array(rows) { row ->
            Array(cols) { col ->
                world.tileView(row, col) ?: TileState(row = row, col = col)
            }
        }

        return GameSnapshot(
            rows = rows,
            cols = cols,
            tileGrid = grid,
            currentMoney = currentMoney,
            currentHeat = currentHeat,
            currentPower = currentPower,
            maxHeat = maxHeat,
            maxPower = maxPower,
            statsPower = statsPower,
            statsHeat = statsHeat,
            statsCash = statsCash,
            selectedPartId = selectedPartId,
            affordablePartIds = affordable,
            hoverRow = hoverRow,
            hoverCol = hoverCol,
            statusMessage = statusMessage,
            version = version,
        )
    }

    companion object {
        const val BASE_ROWS = 11
        const val BASE_COLS = 14
        const val BASE_MONEY = 10.0
        const val BASE_MAX_HEAT = 1000.0
        const val BASE_MAX_POWER = 100.0
        const val BASE_LOOP_WAIT_MS = 1000L
        const val SAVE_INTERVAL_MS = 60_000L
        const val VERSION = "0.1.0"
    }
}
