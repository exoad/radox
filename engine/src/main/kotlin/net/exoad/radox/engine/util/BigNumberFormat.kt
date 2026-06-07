package net.exoad.radox.engine.util

import kotlin.math.floor
import kotlin.math.round

private val suffixes = listOf("K", "M", "B", "T", "Qa", "Qi", "Sx", "Sp", "Oc", "No", "Dc")

fun formatNumber(num: Double, places: Int? = null): String {
    if (num.isNaN() || num.isInfinite()) return num.toString()
    if (num == 0.0) return "0"

    var value = num
    val floorNum = floor(num).toLong().toString()

    if (places != null) {
        val magnitude = (floorNum.length - 1) / 3 * 3
        val divisor = powerOfTen(magnitude - places)
        value = round(num / divisor) * divisor
    }

    val exponentMatch = Regex("""(([1-9])(\.([0-9]+))?)e\+([0-9]+)""").find(floor(value).toLong().toString())
    if (exponentMatch != null) {
        val groups = exponentMatch.groupValues
        val exponent = groups[5].toInt()
        val effectivePlaces = places ?: 3
        if (exponent > 35) {
            val decimal = groups[3].take(effectivePlaces + 1)
            return groups[2] + decimal + "e" + exponent
        }
        val suffixIndex = exponent / 3 - 1
        if (suffixIndex in suffixes.indices) {
            if (groups[4].isNotEmpty()) {
                val combined = groups[2] + groups[4] + "00"
                val splitAt = exponent % 3 + 1
                return combined.substring(0, splitAt) + "." +
                    combined.substring(splitAt, (splitAt + effectivePlaces).coerceAtMost(combined.length)) +
                    suffixes[suffixIndex]
            }
            val combined = groups[2] + "00"
            return combined.substring(0, exponent % 3 + 1) + suffixes[suffixIndex]
        }
    }

    val magnitude = (floorNum.length - 1) / 3 * 3
    val scaled = floor(value / powerOfTen(magnitude - 3)) / 1000.0
    val suffix = if (magnitude == 0) "" else suffixes[(magnitude / 3) - 1]
    return scaled.toString() + suffix
}

private fun powerOfTen(exponent: Int): Double {
    var result = 1.0
    repeat(exponent.coerceAtLeast(0)) { result *= 10.0 }
    return result
}
