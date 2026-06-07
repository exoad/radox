package net.exoad.radox.desktop.ui

import org.jetbrains.skia.BlendMode
import org.jetbrains.skia.Canvas
import org.jetbrains.skia.Color
import org.jetbrains.skia.ColorFilter
import org.jetbrains.skia.Data
import org.jetbrains.skia.Paint
import org.jetbrains.skia.Picture
import org.jetbrains.skia.PictureRecorder
import org.jetbrains.skia.Rect
import org.jetbrains.skia.svg.SVGDOM

object PhosphorIconCache {
    private const val VIEWBOX_SIZE = 256f
    private val svgCache = mutableMapOf<String, SVGDOM>()
    private val pictureCache = mutableMapOf<Pair<String, Int>, Picture>()
    private val tintPaint = Paint()

    fun drawIcon(
        canvas: Canvas,
        iconName: String,
        x: Float,
        y: Float,
        size: Float,
    ) {
        drawIconTinted(canvas, iconName, x, y, size, null)
    }

    fun drawIconTinted(
        canvas: Canvas,
        iconName: String,
        x: Float,
        y: Float,
        size: Float,
        tintColor: Int?,
        alpha: Int = 255,
    ) {
        val bucket = size.toInt().coerceIn(8, 128)
        val picture = pictureCache.getOrPut(iconName to bucket) {
            rasterize(iconName, bucket.toFloat())
        }
        canvas.save()
        canvas.translate(x, y)
        if (tintColor != null || alpha < 255) {
            val tint = tintColor ?: Color.WHITE
            tintPaint.color = tint
            tintPaint.colorFilter = ColorFilter.makeBlend(tint, BlendMode.SRC_IN)
            tintPaint.alpha = alpha
            canvas.drawPicture(picture, null, tintPaint)
        } else {
            canvas.drawPicture(picture)
        }
        canvas.restore()
    }

    private fun rasterize(iconName: String, size: Float): Picture {
        val dom = svgCache.getOrPut(iconName) { loadIcon(iconName) }
        dom.setContainerSize(VIEWBOX_SIZE, VIEWBOX_SIZE)

        val recorder = PictureRecorder()
        val bounds = Rect.makeWH(size, size)
        val canvas = recorder.beginRecording(bounds)
        val scale = size / VIEWBOX_SIZE
        canvas.scale(scale, scale)
        dom.render(canvas)
        return recorder.finishRecordingAsPicture()
    }

    private fun loadIcon(iconName: String): SVGDOM {
        val path = PhosphorIcons.duotoneResource(iconName)
        val bytes = PhosphorIconCache::class.java.getResourceAsStream(path)?.use { it.readBytes() }
            ?: error("Missing icon resource: $path")
        return SVGDOM(Data.makeFromBytes(bytes)).also {
            it.setContainerSize(VIEWBOX_SIZE, VIEWBOX_SIZE)
        }
    }
}
