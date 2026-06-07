package net.exoad.radox.desktop.ui

import org.jetbrains.skia.Color

object GruvboxTheme {
    val bg = Color.makeRGB(40, 40, 40)
    val surface0 = Color.makeRGB(50, 48, 47)
    val surface1 = Color.makeRGB(60, 56, 54)
    val surface2 = Color.makeRGB(80, 73, 69)

    val fg = Color.makeRGB(235, 219, 178)
    val fgMuted = Color.makeRGB(168, 153, 132)

    val yellow = Color.makeRGB(250, 189, 47)
    val green = Color.makeRGB(184, 187, 38)
    val blue = Color.makeRGB(131, 165, 152)
    val orange = Color.makeRGB(254, 128, 25)
    val red = Color.makeRGB(251, 73, 52)
    val aqua = Color.makeRGB(142, 192, 124)
    val purple = Color.makeRGB(211, 134, 155)

    const val radiusPanel = 12f
    const val radiusCell = 8f
    const val radiusItem = 10f

    fun outlineAlpha(): Int = Color.makeARGB(102, 80, 73, 69)
}

enum class CellVisualState {
    Empty,
    Hover,
    Filled,
}
