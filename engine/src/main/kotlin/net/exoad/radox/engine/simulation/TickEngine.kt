package net.exoad.radox.engine.simulation

import net.exoad.radox.engine.ecs.ReactorWorld
import net.exoad.radox.engine.ecs.SystemScheduler
import net.exoad.radox.engine.ecs.TickContext
import net.exoad.radox.engine.ecs.systems.AutoSellSystem
import net.exoad.radox.engine.ecs.systems.CapPowerSystem
import net.exoad.radox.engine.ecs.systems.GenerationSystem
import net.exoad.radox.engine.ecs.systems.MeltdownSystem
import net.exoad.radox.engine.ecs.systems.ReactorHeatSystem
import net.exoad.radox.engine.ecs.systems.StatsSystem
import net.exoad.radox.engine.ecs.systems.VentSystem
import net.exoad.radox.engine.model.GameState

object TickEngine {
    private val scheduler = SystemScheduler(
        listOf(
            StatsSystem(),
            GenerationSystem(),
            VentSystem(),
            ReactorHeatSystem(),
            CapPowerSystem(),
            AutoSellSystem(),
            MeltdownSystem(),
            StatsSystem(),
        ),
    )

    private val tickContext = TickContext()

    fun tick(state: GameState): TickResult {
        if (state.hasMeltedDown) return TickResult()
        tickContext.clear()
        scheduler.tick(state.world, tickContext)
        return TickResult(events = tickContext.events.drain())
    }

    fun updateTiles(state: GameState) {
        StatsSystem().run(state.world, tickContext)
    }

    fun updateWorldStats(world: ReactorWorld) {
        StatsSystem().run(world, tickContext)
    }
}
