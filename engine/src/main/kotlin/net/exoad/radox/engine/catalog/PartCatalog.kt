package net.exoad.radox.engine.catalog

data class PartDefinition(
    val id: String,
    val type: String,
    val level: Int,
    val title: String,
    val category: PartCategory,
    val baseCost: Double,
    val baseTicks: Int = 0,
    val basePower: Double = 0.0,
    val baseHeat: Double = 0.0,
    val baseContainment: Double = 0.0,
    val baseVent: Double = 0.0,
    val baseReactorPower: Double = 0.0,
    val baseReactorHeat: Double = 0.0,
    val cellCount: Int = 1,
    val iconName: String = "question",
)

enum class PartCategory {
    CELL,
    VENT,
    CAPACITOR,
    REFLECTOR,
    HEAT_EXCHANGER,
    HEAT_INLET,
    HEAT_OUTLET,
    COOLANT_CELL,
    REACTOR_PLATING,
    PARTICLE_ACCELERATOR,
}

data class PartRuntime(
    val definition: PartDefinition,
    val cost: Double,
    val ticks: Int,
    val power: Double,
    val heat: Double,
    val containment: Double,
    val vent: Double,
    val reactorPower: Double,
    val reactorHeat: Double,
)

object PartCatalog {
    private val cellPowerMultipliers = listOf(1.0, 4.0, 12.0)
    private val cellHeatMultipliers = listOf(1.0, 8.0, 36.0)

    private val definitions: List<PartDefinition> = listOf(
        PartDefinition(
            id = "uranium1",
            type = "uranium",
            level = 1,
            title = "Uranium Cell",
            category = PartCategory.CELL,
            baseCost = 10.0,
            baseTicks = 15,
            basePower = 1.0,
            baseHeat = 1.0,
            cellCount = 1,
            iconName = "atom",
        ),
        PartDefinition(
            id = "uranium2",
            type = "uranium",
            level = 2,
            title = "Dual Uranium Cell",
            category = PartCategory.CELL,
            baseCost = 25.0,
            baseTicks = 15,
            basePower = 1.0,
            baseHeat = 1.0,
            cellCount = 2,
            iconName = "atom",
        ),
        PartDefinition(
            id = "uranium3",
            type = "uranium",
            level = 3,
            title = "Quad Uranium Cell",
            category = PartCategory.CELL,
            baseCost = 60.0,
            baseTicks = 15,
            basePower = 1.0,
            baseHeat = 1.0,
            cellCount = 4,
            iconName = "atom",
        ),
        PartDefinition(
            id = "vent1",
            type = "vent",
            level = 1,
            title = "Heat Vent",
            category = PartCategory.VENT,
            baseCost = 50.0,
            baseContainment = 80.0,
            baseVent = 4.0,
            iconName = "fan",
        ),
        PartDefinition(
            id = "capacitor1",
            type = "capacitor",
            level = 1,
            title = "Capacitor",
            category = PartCategory.CAPACITOR,
            baseCost = 1000.0,
            baseContainment = 10.0,
            baseReactorPower = 100.0,
            iconName = "battery-full",
        ),
    )

    private val byId: Map<String, PartDefinition> = definitions.associateBy { it.id }
    private val idToIndex: Map<String, Int> = definitions.indices.associate { definitions[it].id to it }
    private val indexToId: List<String> = definitions.map { it.id }

    fun definition(id: String): PartDefinition? = byId[id]

    fun indexOf(id: String): Int = idToIndex[id] ?: error("Unknown part: $id")

    fun idByIndex(index: Int): String? = indexToId.getOrNull(index)

    fun byIndex(index: Int): PartDefinition = definitions[index]

    fun runtime(id: String): PartRuntime {
        val def = definition(id) ?: error("Unknown part: $id")
        return buildRuntime(def)
    }

    fun allPartIds(): List<String> = definitions.map { it.id }

    fun unlockedPartIds(): List<String> = allPartIds()

    private fun buildRuntime(def: PartDefinition): PartRuntime {
        return when (def.category) {
            PartCategory.CELL -> {
                val levelIndex = def.level - 1
                PartRuntime(
                    definition = def,
                    cost = def.baseCost,
                    ticks = def.baseTicks,
                    power = def.basePower * cellPowerMultipliers[levelIndex],
                    heat = def.baseHeat * cellHeatMultipliers[levelIndex],
                    containment = 0.0,
                    vent = 0.0,
                    reactorPower = 0.0,
                    reactorHeat = 0.0,
                )
            }
            PartCategory.VENT -> PartRuntime(
                definition = def,
                cost = def.baseCost,
                ticks = 0,
                power = 0.0,
                heat = 0.0,
                containment = def.baseContainment,
                vent = def.baseVent,
                reactorPower = 0.0,
                reactorHeat = 0.0,
            )
            PartCategory.CAPACITOR -> PartRuntime(
                definition = def,
                cost = def.baseCost,
                ticks = 0,
                power = 0.0,
                heat = 0.0,
                containment = def.baseContainment,
                vent = 0.0,
                reactorPower = def.baseReactorPower,
                reactorHeat = 0.0,
            )
            else -> PartRuntime(
                definition = def,
                cost = def.baseCost,
                ticks = def.baseTicks,
                power = def.basePower,
                heat = def.baseHeat,
                containment = def.baseContainment,
                vent = def.baseVent,
                reactorPower = def.baseReactorPower,
                reactorHeat = def.baseReactorHeat,
            )
        }
    }
}
