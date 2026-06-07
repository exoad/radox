package net.exoad.radox.engine.simulation

data class CellGenerationEvent(
    val row: Int,
    val col: Int,
    val power: Double,
    val heat: Double,
)

data class TickResult(
    val events: List<CellGenerationEvent> = emptyList(),
)

class GenerationEventBuffer {
    private val events = ArrayList<CellGenerationEvent>(32)

    fun clear() {
        events.clear()
    }

    fun add(row: Int, col: Int, power: Double, heat: Double) {
        if (power == 0.0 && heat == 0.0) return
        events.add(CellGenerationEvent(row, col, power, heat))
    }

    fun drain(): List<CellGenerationEvent> {
        val copy = events.toList()
        events.clear()
        return copy
    }

    fun isEmpty(): Boolean = events.isEmpty()
}
