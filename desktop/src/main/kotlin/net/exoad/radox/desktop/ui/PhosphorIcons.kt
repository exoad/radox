package net.exoad.radox.desktop.ui

import net.exoad.radox.engine.catalog.PartCategory

object PhosphorIcons {
    const val MONEY = "currency-dollar"
    const val POWER = "lightning"
    const val HEAT = "thermometer-hot"
    const val PARTS = "squares-four"
    const val UNKNOWN = "question"

    fun duotoneResource(iconName: String): String =
        "/assets/phosphor/duotone/$iconName-duotone.svg"

    fun forPart(iconName: String): String = iconName

    fun forCategory(category: PartCategory): String = when (category) {
        PartCategory.CELL -> "atom"
        PartCategory.VENT -> "fan"
        PartCategory.CAPACITOR -> "battery-full"
        PartCategory.REFLECTOR -> "squares-four"
        PartCategory.HEAT_EXCHANGER -> "fan"
        PartCategory.HEAT_INLET -> "thermometer-hot"
        PartCategory.HEAT_OUTLET -> "lightning"
        PartCategory.COOLANT_CELL -> "battery-full"
        PartCategory.REACTOR_PLATING -> "squares-four"
        PartCategory.PARTICLE_ACCELERATOR -> "atom"
    }
}
