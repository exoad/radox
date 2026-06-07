package net.exoad.radox.engine.ecs

import net.exoad.radox.engine.catalog.PartCatalog
import net.exoad.radox.engine.catalog.PartCategory
import net.exoad.radox.engine.catalog.PartRuntime
import net.exoad.radox.engine.model.GameState
import net.exoad.radox.engine.model.TileState

class ReactorWorld(
    val rows: Int,
    val cols: Int,
) {
    val slotCount: Int = rows * cols

    var currentMoney: Double = GameState.BASE_MONEY
    var currentHeat: Double = 0.0
    var currentPower: Double = 0.0
    var maxHeat: Double = GameState.BASE_MAX_HEAT
    var maxPower: Double = GameState.BASE_MAX_POWER
    var statsPower: Double = 0.0
    var statsHeat: Double = 0.0
    var statsCash: Double = 0.0
    var autoSellMultiplier: Double = 0.0
    var hasMeltedDown: Boolean = false

    val partDefId = IntArray(slotCount) { NO_PART }
    val ticksRemaining = IntArray(slotCount)
    val heatContained = DoubleArray(slotCount)
    val activated = BooleanArray(slotCount)

    val powerPerTick = DoubleArray(slotCount)
    val heatPerTick = DoubleArray(slotCount)
    val maxContainment = DoubleArray(slotCount)
    val ventRate = DoubleArray(slotCount)
    val reactorPowerBonus = DoubleArray(slotCount)

    val categoryIndex = CategoryIndex()

    fun index(row: Int, col: Int): Int = row * cols + col

    fun rowOf(index: Int): Int = index / cols

    fun colOf(index: Int): Int = index % cols

    fun hasPart(index: Int): Boolean = partDefId[index] != NO_PART

    fun tileView(row: Int, col: Int): TileState? {
        if (row !in 0 until rows || col !in 0 until cols) return null
        val index = index(row, col)
        if (!hasPart(index)) {
            return TileState(row = row, col = col)
        }
        return TileState(
            row = row,
            col = col,
            partId = PartCatalog.idByIndex(partDefId[index]),
            ticks = ticksRemaining[index],
            heatContained = heatContained[index],
            activated = activated[index],
        )
    }

    fun placePart(row: Int, col: Int, partId: String, runtime: PartRuntime): Boolean {
        val entity = index(row, col)
        if (hasPart(entity)) return false

        val defIndex = PartCatalog.indexOf(partId)
        partDefId[entity] = defIndex
        ticksRemaining[entity] = runtime.ticks
        heatContained[entity] = 0.0
        activated[entity] = true
        powerPerTick[entity] = runtime.power
        heatPerTick[entity] = runtime.heat
        maxContainment[entity] = runtime.containment
        ventRate[entity] = runtime.vent
        reactorPowerBonus[entity] = runtime.reactorPower

        categoryIndex.add(entity, runtime.definition.category)
        return true
    }

    fun clearPart(entity: EntityId) {
        if (!hasPart(entity)) return
        val category = PartCatalog.byIndex(partDefId[entity]).category
        categoryIndex.remove(entity, category)

        partDefId[entity] = NO_PART
        ticksRemaining[entity] = 0
        heatContained[entity] = 0.0
        activated[entity] = false
        powerPerTick[entity] = 0.0
        heatPerTick[entity] = 0.0
        maxContainment[entity] = 0.0
        ventRate[entity] = 0.0
        reactorPowerBonus[entity] = 0.0
    }

    fun clearAllParts() {
        for (entity in 0 until slotCount) {
            if (hasPart(entity)) {
                clearPart(entity)
            }
        }
        categoryIndex.clearAll()
    }

    companion object {
        const val NO_PART = -1
    }
}
