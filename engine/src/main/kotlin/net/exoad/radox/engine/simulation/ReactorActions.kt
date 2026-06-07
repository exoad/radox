package net.exoad.radox.engine.simulation

import net.exoad.radox.engine.catalog.PartCatalog
import net.exoad.radox.engine.model.GameState

object ReactorActions {
    fun placePart(state: GameState, row: Int, col: Int, partId: String): Boolean {
        if (state.tileAt(row, col)?.partId != null) return false

        val runtime = PartCatalog.runtime(partId)
        if (state.currentMoney < runtime.cost) return false

        state.currentMoney -= runtime.cost
        val placed = state.world.placePart(row, col, partId, runtime)
        if (!placed) return false

        TickEngine.updateTiles(state)
        return true
    }

    fun removePart(state: GameState, row: Int, col: Int): Boolean {
        val tile = state.tileAt(row, col) ?: return false
        val partId = tile.partId ?: return false
        val runtime = PartCatalog.runtime(partId)
        val entity = state.world.index(row, col)

        state.currentMoney += sellValue(
            runtime.cost,
            state.world.ticksRemaining[entity],
            runtime.ticks,
            state.world.heatContained[entity],
            runtime.containment,
        )
        state.world.clearPart(entity)
        TickEngine.updateTiles(state)
        return true
    }

    fun sellPower(state: GameState): Double {
        if (state.currentPower <= 0.0) return 0.0
        val sold = state.currentPower
        state.currentMoney += sold
        state.currentPower = 0.0
        return sold
    }

    private fun sellValue(
        cost: Double,
        ticks: Int,
        maxTicks: Int,
        heatContained: Double,
        containment: Double,
    ): Double {
        if (maxTicks > 0) {
            return kotlin.math.ceil(ticks.toDouble() / maxTicks * cost)
        }
        if (containment > 0.0) {
            return cost - kotlin.math.ceil(heatContained / containment * cost)
        }
        return cost
    }
}
