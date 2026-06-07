package net.exoad.radox.desktop.ui

import net.exoad.radox.engine.catalog.PartCategory
import org.jetbrains.skia.Color

object PartColors {
    fun accent(type: String, category: PartCategory): Int {
        return Color.makeARGB(48, Color.getR(iconTint(type, category)), Color.getG(iconTint(type, category)), Color.getB(iconTint(type, category)))
    }

    fun iconTint(type: String, category: PartCategory): Int {
        return when (type) {
            "uranium" -> GruvboxTheme.green
            "vent" -> GruvboxTheme.blue
            "capacitor" -> GruvboxTheme.yellow
            else -> when (category) {
                PartCategory.CELL -> GruvboxTheme.green
                PartCategory.VENT -> GruvboxTheme.blue
                PartCategory.CAPACITOR -> GruvboxTheme.yellow
                else -> GruvboxTheme.aqua
            }
        }
    }
}
