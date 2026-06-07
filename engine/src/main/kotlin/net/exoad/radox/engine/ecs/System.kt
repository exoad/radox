package net.exoad.radox.engine.ecs

typealias EntityId = Int

interface System {
    fun run(world: ReactorWorld, ctx: TickContext)
}

class SystemScheduler(
    private val systems: List<System>,
) {
    fun tick(world: ReactorWorld, ctx: TickContext) {
        for (system in systems) {
            system.run(world, ctx)
        }
    }
}
