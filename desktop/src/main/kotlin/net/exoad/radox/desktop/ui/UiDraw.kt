package net.exoad.radox.desktop.ui

import org.jetbrains.skia.Canvas
import org.jetbrains.skia.Paint
import org.jetbrains.skia.PaintMode
import org.jetbrains.skia.RRect
import org.jetbrains.skia.Rect

object UiDraw {
    private val fillPaint = Paint().apply { mode = PaintMode.FILL }
    private val strokePaint = Paint().apply { mode = PaintMode.STROKE; strokeWidth = 1f }

    fun drawRoundRect(
        canvas: Canvas,
        rect: Rect,
        radius: Float,
        fillColor: Int,
        strokeColor: Int? = null,
    ) {
        val rrect = RRect.makeXYWH(rect.left, rect.top, rect.width, rect.height, radius)
        fillPaint.color = fillColor
        canvas.drawRRect(rrect, fillPaint)
        if (strokeColor != null) {
            strokePaint.color = strokeColor
            canvas.drawRRect(rrect, strokePaint)
        }
    }

    fun drawPanel(canvas: Canvas, rect: Rect, elevation: Int = 0) {
        val fill = when (elevation) {
            2 -> GruvboxTheme.surface1
            1 -> GruvboxTheme.surface0
            else -> GruvboxTheme.surface0
        }
        drawRoundRect(canvas, rect, GruvboxTheme.radiusPanel, fill, GruvboxTheme.outlineAlpha())
    }

    fun drawCell(
        canvas: Canvas,
        rect: Rect,
        state: CellVisualState,
        accentColor: Int? = null,
    ) {
        val fill = when (state) {
            CellVisualState.Empty -> GruvboxTheme.surface1
            CellVisualState.Hover -> GruvboxTheme.surface2
            CellVisualState.Filled -> GruvboxTheme.surface0
        }
        val stroke = when (state) {
            CellVisualState.Hover -> GruvboxTheme.fgMuted
            else -> GruvboxTheme.outlineAlpha()
        }
        drawRoundRect(canvas, rect, GruvboxTheme.radiusCell, fill, stroke)

        if (state == CellVisualState.Filled && accentColor != null) {
            val inset = rect.inflate(-3f)
            drawRoundRect(canvas, inset, GruvboxTheme.radiusCell - 2f, accentColor, null)
        }
    }
}
