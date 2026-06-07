package net.exoad.radox.engine

import net.exoad.radox.engine.model.GameState
import net.exoad.radox.engine.save.SaveCodec
import net.exoad.radox.engine.simulation.ReactorActions
import net.exoad.radox.engine.simulation.TickEngine
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TickEngineTest {
    @Test
    fun uraniumCellIncreasesStatsPowerAfterTick() {
        val state = GameState()
        ReactorActions.placePart(state, row = 0, col = 0, partId = "uranium1")

        val result = TickEngine.tick(state)

        assertEquals(1.0, state.statsPower)
        assertEquals(1.0, state.currentMoney)
        assertEquals(1, result.events.size)
        assertEquals(0, result.events[0].row)
        assertEquals(0, result.events[0].col)
        assertEquals(1.0, result.events[0].power)
        assertEquals(1.0, result.events[0].heat)
    }

    @Test
    fun ventReducesTileHeatOverTicks() {
        val state = GameState()
        state.currentMoney = 100.0
        ReactorActions.placePart(state, row = 0, col = 0, partId = "vent1")
        state.setHeatContained(0, 0, 20.0)

        TickEngine.tick(state)

        assertEquals(16.0, state.tileAt(0, 0)!!.heatContained)
    }

    @Test
    fun generationEventsOnlyForActiveCells() {
        val state = GameState()
        ReactorActions.placePart(state, row = 0, col = 0, partId = "uranium1")
        repeat(15) { TickEngine.tick(state) }

        val result = TickEngine.tick(state)
        assertTrue(result.events.isEmpty())
    }
}

class SaveCodecTest {
    @Test
    fun roundTripPreservesGridAndMoney() {
        val original = GameState()
        original.currentMoney = 100.0
        ReactorActions.placePart(original, row = 1, col = 2, partId = "uranium2")
        original.currentPower = 5.0

        val restored = SaveCodec.decode(SaveCodec.encode(original))

        assertEquals(75.0, restored.currentMoney)
        assertEquals(5.0, restored.currentPower)
        assertEquals("uranium2", restored.tileAt(1, 2)?.partId)
        assertEquals(15, restored.tileAt(1, 2)?.ticks)
    }
}
