package net.exoad.radox.desktop

import net.exoad.radox.engine.catalog.PartCatalog
import net.exoad.radox.engine.model.GameSnapshot

object Layout {
    const val STATS_BAR_HEIGHT = 48f
    const val PARTS_PANEL_WIDTH = 220f
    const val GRID_PADDING = 12f
    const val PART_ITEM_HEIGHT = 48f
    const val PART_ICON_SIZE = 24f
    const val PART_TEXT_OFFSET = 36f
    const val PART_LIST_START = STATS_BAR_HEIGHT + 36f
    const val MIN_CELL_SIZE = 28f

    fun gridOriginX(): Float = PARTS_PANEL_WIDTH

    fun gridOriginY(): Float = STATS_BAR_HEIGHT

    fun cellSize(stateRows: Int, stateCols: Int, width: Float, height: Float): Float {
        val availableWidth = width - gridOriginX() - GRID_PADDING * 2
        val availableHeight = height - gridOriginY() - GRID_PADDING * 2
        val byWidth = availableWidth / stateCols
        val byHeight = availableHeight / stateRows
        return maxOf(MIN_CELL_SIZE, minOf(byWidth, byHeight))
    }
}

data class LogicalPoint(val x: Float, val y: Float)

data class CellHit(val row: Int, val col: Int)

object LayoutEngine {
    fun toLogical(x: Float, y: Float, contentScale: Float): LogicalPoint {
        val scale = if (contentScale <= 0f) 1f else contentScale
        return LogicalPoint(x / scale, y / scale)
    }

    fun partAt(logicalX: Float, logicalY: Float): String? {
        if (logicalX > Layout.PARTS_PANEL_WIDTH || logicalY < Layout.STATS_BAR_HEIGHT) return null
        if (logicalY < Layout.PART_LIST_START) return null
        val index = ((logicalY - Layout.PART_LIST_START) / Layout.PART_ITEM_HEIGHT).toInt()
        return PartCatalog.unlockedPartIds().getOrNull(index)
    }

    fun cellAt(
        logicalX: Float,
        logicalY: Float,
        snapshot: GameSnapshot,
        width: Float,
        height: Float,
    ): CellHit? {
        val cellSize = Layout.cellSize(snapshot.rows, snapshot.cols, width, height)
        val originX = Layout.gridOriginX() + Layout.GRID_PADDING
        val originY = Layout.gridOriginY() + Layout.GRID_PADDING

        if (logicalX < originX || logicalY < originY) return null

        val col = ((logicalX - originX) / cellSize).toInt()
        val row = ((logicalY - originY) / cellSize).toInt()

        if (row !in 0 until snapshot.rows || col !in 0 until snapshot.cols) return null
        return CellHit(row, col)
    }

    fun cellRect(
        row: Int,
        col: Int,
        snapshot: GameSnapshot,
        width: Float,
        height: Float,
    ): org.jetbrains.skia.Rect {
        val cellSize = Layout.cellSize(snapshot.rows, snapshot.cols, width, height)
        val originX = Layout.gridOriginX() + Layout.GRID_PADDING
        val originY = Layout.gridOriginY() + Layout.GRID_PADDING
        val x = originX + col * cellSize
        val y = originY + row * cellSize
        return org.jetbrains.skia.Rect.makeXYWH(x, y, cellSize - 1f, cellSize - 1f)
    }
}
