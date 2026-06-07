package net.exoad.radox.engine.save

import kotlinx.serialization.Serializable

@Serializable
data class SavedTile(
    val row: Int,
    val col: Int,
    val partId: String?,
    val ticks: Int = 0,
    val heatContained: Double = 0.0,
    val activated: Boolean = false,
)

@Serializable
data class SaveFile(
    val version: String,
    val rows: Int,
    val cols: Int,
    val tiles: List<SavedTile>,
    val currentMoney: Double,
    val currentHeat: Double,
    val currentPower: Double,
    val maxHeat: Double,
    val maxPower: Double,
)
