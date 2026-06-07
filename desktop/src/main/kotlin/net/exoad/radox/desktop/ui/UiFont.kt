package net.exoad.radox.desktop.ui

import org.jetbrains.skia.Data
import org.jetbrains.skia.Font
import org.jetbrains.skia.FontEdging
import org.jetbrains.skia.FontHinting
import org.jetbrains.skia.FontMgr
import org.jetbrains.skia.FontStyle
import org.jetbrains.skia.Typeface

object UiFont {
    private val fontMgr: FontMgr = FontMgr.default
    private val cache = mutableMapOf<Pair<Float, Boolean>, Font>()

    private val regularTypeface: Typeface = loadBundled("/fonts/Inter-Regular.ttf")
        ?: fallbackTypeface()

    private val semiBoldTypeface: Typeface = loadBundled("/fonts/Inter-SemiBold.ttf")
        ?: regularTypeface

    fun regular(size: Float): Font = cache.getOrPut(size to false) {
        makeFont(regularTypeface, size)
    }

    fun semiBold(size: Float): Font = cache.getOrPut(size to true) {
        makeFont(semiBoldTypeface, size)
    }

    private fun loadBundled(path: String): Typeface? {
        val bytes = UiFont::class.java.getResourceAsStream(path)?.use { it.readBytes() } ?: return null
        return fontMgr.makeFromData(Data.makeFromBytes(bytes))
    }

    private fun fallbackTypeface(): Typeface {
        val candidates = listOf(
            ".AppleSystemUIFont",
            "Helvetica Neue",
            "Segoe UI",
            "DejaVu Sans",
            "Sans Serif",
        )
        for (name in candidates) {
            fontMgr.matchFamilyStyle(name, FontStyle.NORMAL)?.let { return it }
        }
        error("No usable UI font found")
    }

    private fun makeFont(typeface: Typeface, size: Float): Font {
        return Font(typeface, size).apply {
            edging = FontEdging.SUBPIXEL_ANTI_ALIAS
            hinting = FontHinting.NORMAL
        }
    }
}
