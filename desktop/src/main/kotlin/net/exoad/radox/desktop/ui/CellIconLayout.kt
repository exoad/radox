package net.exoad.radox.desktop.ui

import org.jetbrains.skia.Rect

data class IconSlot(val rect: Rect)

object CellIconLayout {
    fun slots(cellCount: Int, bounds: Rect): List<IconSlot> {
        val count = cellCount.coerceAtLeast(1)
        val padding = bounds.width * 0.08f
        val inner = Rect.makeLTRB(
            bounds.left + padding,
            bounds.top + padding,
            bounds.right - padding,
            bounds.bottom - padding,
        )

        return when (count) {
            1 -> listOf(IconSlot(centered(inner, inner.width * 0.55f, inner.height * 0.55f)))
            2 -> {
                val size = minOf(inner.width * 0.42f, inner.height * 0.55f)
                val gap = inner.width * 0.06f
                val totalWidth = size * 2 + gap
                val startX = inner.left + (inner.width - totalWidth) / 2f
                val y = inner.top + (inner.height - size) / 2f
                listOf(
                    IconSlot(Rect.makeXYWH(startX, y, size, size)),
                    IconSlot(Rect.makeXYWH(startX + size + gap, y, size, size)),
                )
            }
            3 -> {
                val size = minOf(inner.width * 0.36f, inner.height * 0.36f)
                val gapX = inner.width * 0.05f
                val gapY = inner.height * 0.05f
                val topY = inner.top + inner.height * 0.12f
                val bottomY = topY + size + gapY
                val topTotal = size * 2 + gapX
                val topStart = inner.left + (inner.width - topTotal) / 2f
                listOf(
                    IconSlot(Rect.makeXYWH(topStart, topY, size, size)),
                    IconSlot(Rect.makeXYWH(topStart + size + gapX, topY, size, size)),
                    IconSlot(Rect.makeXYWH(inner.left + (inner.width - size) / 2f, bottomY, size, size)),
                )
            }
            else -> {
                val size = minOf(inner.width * 0.4f, inner.height * 0.4f)
                val gapX = inner.width * 0.05f
                val gapY = inner.height * 0.05f
                val gridW = size * 2 + gapX
                val gridH = size * 2 + gapY
                val startX = inner.left + (inner.width - gridW) / 2f
                val startY = inner.top + (inner.height - gridH) / 2f
                listOf(
                    IconSlot(Rect.makeXYWH(startX, startY, size, size)),
                    IconSlot(Rect.makeXYWH(startX + size + gapX, startY, size, size)),
                    IconSlot(Rect.makeXYWH(startX, startY + size + gapY, size, size)),
                    IconSlot(Rect.makeXYWH(startX + size + gapX, startY + size + gapY, size, size)),
                )
            }
        }
    }

    private fun centered(bounds: Rect, width: Float, height: Float): Rect {
        return Rect.makeXYWH(
            bounds.left + (bounds.width - width) / 2f,
            bounds.top + (bounds.height - height) / 2f,
            width,
            height,
        )
    }
}
