package net.exoad.radox.engine.ecs

import net.exoad.radox.engine.catalog.PartCategory

class CategoryIndex {
    private val lists = PartCategory.entries.associateWith { mutableListOf<EntityId>() }

    fun add(entity: EntityId, category: PartCategory) {
        lists.getValue(category).add(entity)
    }

    fun remove(entity: EntityId, category: PartCategory) {
        lists.getValue(category).remove(entity)
    }

    fun entities(category: PartCategory): List<EntityId> = lists.getValue(category)

    fun clearAll() {
        for (list in lists.values) {
            list.clear()
        }
    }
}
