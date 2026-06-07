package net.exoad.radox.engine.save

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import net.exoad.radox.engine.catalog.PartCatalog
import net.exoad.radox.engine.ecs.ReactorWorld
import net.exoad.radox.engine.model.GameState
import net.exoad.radox.engine.simulation.TickEngine
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.exists
import kotlin.io.path.readText
import kotlin.io.path.writeText

object SaveCodec {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    fun defaultSavePath(): Path {
        val home = System.getProperty("user.home")
        return Path.of(home, ".radox", "save.json")
    }

    fun encode(state: GameState): String {
        val world = state.world
        val save = SaveFile(
            version = GameState.VERSION,
            rows = state.rows,
            cols = state.cols,
            tiles = buildSavedTiles(world),
            currentMoney = state.currentMoney,
            currentHeat = state.currentHeat,
            currentPower = state.currentPower,
            maxHeat = state.maxHeat,
            maxPower = state.maxPower,
        )
        return json.encodeToString(save)
    }

    fun decode(text: String): GameState {
        val save = json.decodeFromString<SaveFile>(text)
        val state = GameState(rows = save.rows, cols = save.cols)
        val world = state.world
        world.currentMoney = save.currentMoney
        world.currentHeat = save.currentHeat
        world.currentPower = save.currentPower
        world.maxHeat = save.maxHeat
        world.maxPower = save.maxPower

        for (saved in save.tiles) {
            val partId = saved.partId ?: continue
            val runtime = PartCatalog.runtime(partId)
            world.placePart(saved.row, saved.col, partId, runtime)
            val entity = world.index(saved.row, saved.col)
            world.ticksRemaining[entity] = saved.ticks
            world.heatContained[entity] = saved.heatContained
            world.activated[entity] = saved.activated
        }
        TickEngine.updateTiles(state)
        return state
    }

    fun load(path: Path = defaultSavePath()): GameState? {
        if (!path.exists()) return null
        return decode(path.readText())
    }

    fun save(state: GameState, path: Path = defaultSavePath()) {
        path.parent?.createDirectories()
        path.writeText(encode(state))
    }

    private fun buildSavedTiles(world: ReactorWorld): List<SavedTile> {
        val tiles = ArrayList<SavedTile>()
        for (entity in 0 until world.slotCount) {
            if (!world.hasPart(entity)) continue
            tiles.add(
                SavedTile(
                    row = world.rowOf(entity),
                    col = world.colOf(entity),
                    partId = PartCatalog.idByIndex(world.partDefId[entity]),
                    ticks = world.ticksRemaining[entity],
                    heatContained = world.heatContained[entity],
                    activated = world.activated[entity],
                ),
            )
        }
        return tiles
    }
}
