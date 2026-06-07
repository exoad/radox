package net.exoad.radox.engine.model

data class TileState(
    val row: Int,
    val col: Int,
    var partId: String? = null,
    var ticks: Int = 0,
    var heatContained: Double = 0.0,
    var activated: Boolean = false,
)

data class GameSnapshot(
    val rows: Int,
    val cols: Int,
    val tileGrid: Array<Array<TileState>>,
    val currentMoney: Double,
    val currentHeat: Double,
    val currentPower: Double,
    val maxHeat: Double,
    val maxPower: Double,
    val statsPower: Double,
    val statsHeat: Double,
    val statsCash: Double,
    val selectedPartId: String?,
    val affordablePartIds: Set<String>,
    val hoverRow: Int = -1,
    val hoverCol: Int = -1,
    val statusMessage: String? = null,
    val version: Long = 0,
) {
    fun tileAt(row: Int, col: Int): TileState? {
        if (row !in 0 until rows || col !in 0 until cols) return null
        return tileGrid[row][col]
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is GameSnapshot) return false
        return version == other.version &&
            rows == other.rows &&
            cols == other.cols &&
            hoverRow == other.hoverRow &&
            hoverCol == other.hoverCol
    }

    override fun hashCode(): Int = version.hashCode()
}
