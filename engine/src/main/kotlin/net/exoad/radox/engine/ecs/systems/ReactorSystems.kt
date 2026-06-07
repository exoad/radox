package net.exoad.radox.engine.ecs.systems

import net.exoad.radox.engine.catalog.PartCategory
import net.exoad.radox.engine.ecs.ReactorWorld
import net.exoad.radox.engine.ecs.System
import net.exoad.radox.engine.ecs.TickContext
import net.exoad.radox.engine.model.GameState

class StatsSystem : System {
    override fun run(world: ReactorWorld, ctx: TickContext) {
        var maxPower = GameState.BASE_MAX_POWER
        var maxHeat = GameState.BASE_MAX_HEAT
        var statsPower = 0.0
        var statsHeat = 0.0

        for (entity in world.categoryIndex.entities(PartCategory.CELL)) {
            if (!world.activated[entity] || world.ticksRemaining[entity] <= 0) continue
            statsPower += world.powerPerTick[entity]
            statsHeat += world.heatPerTick[entity]
        }

        for (entity in world.categoryIndex.entities(PartCategory.CAPACITOR)) {
            if (!world.activated[entity]) continue
            maxPower += world.reactorPowerBonus[entity]
        }

        world.maxPower = maxPower
        world.maxHeat = maxHeat
        world.statsPower = statsPower
        world.statsHeat = statsHeat
        world.statsCash = kotlin.math.ceil(maxPower * world.autoSellMultiplier)
    }
}

class GenerationSystem : System {
    override fun run(world: ReactorWorld, ctx: TickContext) {
        for (entity in world.categoryIndex.entities(PartCategory.CELL)) {
            if (!world.activated[entity] || world.ticksRemaining[entity] <= 0) continue

            val power = world.powerPerTick[entity]
            val heat = world.heatPerTick[entity]
            world.currentPower += power
            world.heatContained[entity] += heat
            world.ticksRemaining[entity] -= 1

            ctx.events.add(
                row = world.rowOf(entity),
                col = world.colOf(entity),
                power = power,
                heat = heat,
            )

            if (world.ticksRemaining[entity] <= 0) {
                world.activated[entity] = false
            }
        }
    }
}

class VentSystem : System {
    override fun run(world: ReactorWorld, ctx: TickContext) {
        for (entity in world.categoryIndex.entities(PartCategory.VENT)) {
            if (!world.activated[entity]) continue
            val ventAmount = world.ventRate[entity]
            world.heatContained[entity] = (world.heatContained[entity] - ventAmount).coerceAtLeast(0.0)
        }
    }
}

class ReactorHeatSystem : System {
    override fun run(world: ReactorWorld, ctx: TickContext) {
        world.currentHeat = (world.currentHeat + world.statsHeat).coerceAtMost(world.maxHeat)
    }
}

class CapPowerSystem : System {
    override fun run(world: ReactorWorld, ctx: TickContext) {
        world.currentPower = world.currentPower.coerceAtMost(world.maxPower)
    }
}

class AutoSellSystem : System {
    override fun run(world: ReactorWorld, ctx: TickContext) {
        if (world.currentPower <= 0.0) return
        world.currentMoney += world.currentPower
        world.currentPower = 0.0
    }
}

class MeltdownSystem : System {
    override fun run(world: ReactorWorld, ctx: TickContext) {
        if (world.currentHeat < world.maxHeat) return
        world.hasMeltedDown = true
        world.clearAllParts()
        world.currentHeat = 0.0
        world.currentPower = 0.0
    }
}
