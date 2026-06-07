package net.exoad.radox.engine.ecs

import net.exoad.radox.engine.simulation.GenerationEventBuffer

class TickContext(
    val events: GenerationEventBuffer = GenerationEventBuffer(),
) {
    fun clear() {
        events.clear()
    }
}
