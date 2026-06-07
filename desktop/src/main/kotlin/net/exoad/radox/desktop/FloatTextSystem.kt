package net.exoad.radox.desktop

import net.exoad.radox.desktop.ui.GruvboxTheme
import net.exoad.radox.desktop.ui.TextRenderer
import net.exoad.radox.engine.util.formatNumber
import org.jetbrains.skia.Canvas
import org.jetbrains.skia.Color
import org.jetbrains.skia.Rect

private data class FloatText(
    val text: String,
    val color: Int,
    val startX: Float,
    val startY: Float,
    val driftX: Float,
    val createdAtNs: Long,
    val durationNs: Long = 900_000_000L,
)

class FloatTextSystem {
    private val texts = ArrayList<FloatText>(16)

    fun spawn(cellRect: Rect, power: Double, heat: Double, nowNs: Long) {
        val centerX = cellRect.left + cellRect.width / 2f
        val centerY = cellRect.top + cellRect.height / 2f
        if (power > 0.0) {
            texts.add(
                FloatText(
                    text = "+${formatNumber(power)}",
                    color = GruvboxTheme.aqua,
                    startX = centerX - 18f,
                    startY = centerY,
                    driftX = -8f,
                    createdAtNs = nowNs,
                ),
            )
        }
        if (heat > 0.0) {
            texts.add(
                FloatText(
                    text = "+${formatNumber(heat)}",
                    color = GruvboxTheme.orange,
                    startX = centerX + 4f,
                    startY = centerY,
                    driftX = 8f,
                    createdAtNs = nowNs,
                ),
            )
        }
    }

    fun update(nowNs: Long) {
        texts.removeAll { nowNs - it.createdAtNs >= it.durationNs }
    }

    fun isEmpty(): Boolean = texts.isEmpty()

    fun draw(canvas: Canvas, nowNs: Long) {
        for (text in texts) {
            val elapsed = (nowNs - text.createdAtNs).coerceAtLeast(0L)
            val progress = (elapsed.toFloat() / text.durationNs.toFloat()).coerceIn(0f, 1f)
            val alpha = ((1f - progress) * 255f).toInt().coerceIn(0, 255)
            val y = text.startY - progress * 40f
            val x = text.startX + text.driftX * progress
            val color = Color.makeARGB(alpha, Color.getR(text.color), Color.getG(text.color), Color.getB(text.color))
            TextRenderer.drawLabel(canvas, text.text, x, y, 11f, color, bold = true)
        }
    }
}
