package net.exoad.radox.desktop.ui

import org.jetbrains.skia.Canvas
import org.jetbrains.skia.Paint
import org.jetbrains.skia.PaintMode

object TextRenderer {
    private val textPaint = Paint().apply { mode = PaintMode.FILL }

    fun drawLabel(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        size: Float,
        color: Int,
        bold: Boolean = false,
    ) {
        val font = if (bold) UiFont.semiBold(size) else UiFont.regular(size)
        textPaint.color = color
        canvas.drawString(text, x, y, font, textPaint)
    }
}
