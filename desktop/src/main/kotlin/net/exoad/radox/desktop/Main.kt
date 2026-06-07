package net.exoad.radox.desktop

import net.exoad.radox.engine.model.GameState
import net.exoad.radox.engine.save.SaveCodec
import org.jetbrains.skia.PixelGeometry
import org.jetbrains.skiko.DefaultConsoleLogger
import org.jetbrains.skiko.SkiaLayer
import org.jetbrains.skiko.SkiaLayerRenderDelegate
import org.jetbrains.skiko.setupSkikoLoggerFactory
import java.awt.Color
import java.awt.Dimension
import java.awt.RenderingHints
import java.awt.Toolkit
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent
import javax.swing.JFrame
import javax.swing.SwingUtilities
import javax.swing.WindowConstants

fun main() {
    setupSkikoLoggerFactory { DefaultConsoleLogger.fromLevel("INFO") }

    SwingUtilities.invokeLater {
        val pixelGeometry = detectPixelGeometry()
        val state = SaveCodec.load() ?: GameState()
        val skiaLayer = SkiaLayer(pixelGeometry = pixelGeometry)
        val controller = GameController(state, skiaLayer)
        val renderer = ReactorRenderer(controller, skiaLayer)

        skiaLayer.renderDelegate = SkiaLayerRenderDelegate(skiaLayer, renderer)
        skiaLayer.addMouseListener(controller.inputHandler)
        skiaLayer.addMouseMotionListener(controller.inputHandler)

        val window = JFrame("Radox").apply {
            defaultCloseOperation = WindowConstants.EXIT_ON_CLOSE
            preferredSize = Dimension(1024, 768)
            background = Color(40, 40, 40)
            contentPane.background = Color(40, 40, 40)
            contentPane.add(skiaLayer)
            addWindowListener(object : WindowAdapter() {
                override fun windowClosing(e: WindowEvent?) {
                    controller.shutdown()
                }
            })
        }

        window.pack()
        window.isVisible = true
        skiaLayer.needRedraw()
        controller.startGameLoop()
    }
}

private fun detectPixelGeometry(): PixelGeometry {
    val hints = Toolkit.getDefaultToolkit().getDesktopProperty("awt.font.desktophints") as? Map<*, *>
    return when (hints?.get(RenderingHints.KEY_TEXT_ANTIALIASING)) {
        RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB -> PixelGeometry.RGB_H
        RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HBGR -> PixelGeometry.BGR_H
        RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_VRGB -> PixelGeometry.RGB_V
        RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_VBGR -> PixelGeometry.BGR_V
        else -> PixelGeometry.UNKNOWN
    }
}
