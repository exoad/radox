package net.exoad.radox.desktop

import net.exoad.radox.desktop.ui.CellIconLayout
import net.exoad.radox.desktop.ui.CellVisualState
import net.exoad.radox.desktop.ui.GruvboxTheme
import net.exoad.radox.desktop.ui.PartColors
import net.exoad.radox.desktop.ui.PhosphorIconCache
import net.exoad.radox.desktop.ui.PhosphorIcons
import net.exoad.radox.desktop.ui.TextRenderer
import net.exoad.radox.desktop.ui.UiDraw
import net.exoad.radox.engine.catalog.PartCatalog
import net.exoad.radox.engine.catalog.PartCategory
import net.exoad.radox.engine.model.GameSnapshot
import net.exoad.radox.engine.util.formatNumber
import org.jetbrains.skia.Canvas
import org.jetbrains.skia.Color
import org.jetbrains.skia.Paint
import org.jetbrains.skia.PaintMode
import org.jetbrains.skia.Rect
import org.jetbrains.skiko.SkiaLayer
import org.jetbrains.skiko.SkikoRenderDelegate

class ReactorRenderer(
    private val controller: GameController,
    private val layer: SkiaLayer,
) : SkikoRenderDelegate {
    private val backgroundPaint = Paint().apply { color = GruvboxTheme.bg; mode = PaintMode.FILL }
    private val selectionPaint = Paint().apply { color = Color.makeARGB(80, 250, 189, 47); mode = PaintMode.FILL }
    private val heatPaint = Paint().apply { color = Color.makeARGB(120, 254, 128, 25); mode = PaintMode.FILL }
    private val affordableStripePaint = Paint().apply { color = GruvboxTheme.green; mode = PaintMode.FILL }
    private val dimOverlayPaint = Paint().apply { color = Color.makeARGB(100, 0, 0, 0); mode = PaintMode.FILL }

    override fun onRender(canvas: Canvas, width: Int, height: Int, nanoTime: Long) {
        val scale = layer.contentScale
        canvas.save()
        canvas.scale(scale, scale)

        val logicalWidth = width / scale
        val logicalHeight = height / scale
        controller.renderWidth = logicalWidth
        controller.renderHeight = logicalHeight
        val snapshot = controller.currentSnapshot()

        canvas.drawRect(Rect.makeWH(logicalWidth, logicalHeight), backgroundPaint)
        drawStatsBar(canvas, logicalWidth, snapshot)
        drawPartsPanel(canvas, logicalHeight, snapshot)
        drawReactorGrid(canvas, logicalWidth, logicalHeight, snapshot)
        controller.floatTexts.draw(canvas, nanoTime)
        drawStatus(canvas, logicalWidth, snapshot)

        canvas.restore()
    }

    private fun drawStatus(canvas: Canvas, width: Float, snapshot: GameSnapshot) {
        val message = snapshot.statusMessage ?: return
        TextRenderer.drawLabel(
            canvas,
            message,
            width / 2f - message.length * 3.5f,
            Layout.STATS_BAR_HEIGHT - 8f,
            12f,
            GruvboxTheme.red,
            bold = true,
        )
    }

    private fun drawStatsBar(canvas: Canvas, width: Float, snapshot: GameSnapshot) {
        UiDraw.drawPanel(canvas, Rect.makeWH(width, Layout.STATS_BAR_HEIGHT), elevation = 1)

        var x = 16f
        val y = 30f
        val iconSize = 18f
        val sectionGap = 24f

        x = drawStat(canvas, x, y, iconSize, PhosphorIcons.MONEY, "Money: $${formatNumber(snapshot.currentMoney)}", GruvboxTheme.yellow)
        x += sectionGap
        x = drawStat(
            canvas,
            x,
            y,
            iconSize,
            PhosphorIcons.POWER,
            "Power: ${formatNumber(snapshot.currentPower)} / ${formatNumber(snapshot.maxPower)}",
            GruvboxTheme.aqua,
        )
        x += sectionGap
        x = drawStat(
            canvas,
            x,
            y,
            iconSize,
            PhosphorIcons.HEAT,
            "Heat: ${formatNumber(snapshot.currentHeat)} / ${formatNumber(snapshot.maxHeat)}",
            GruvboxTheme.orange,
        )
        x += sectionGap
        drawStat(canvas, x, y, iconSize, PhosphorIcons.POWER, "$/tick: ${formatNumber(snapshot.statsPower)}", GruvboxTheme.green)
    }

    private fun drawStat(
        canvas: Canvas,
        x: Float,
        y: Float,
        iconSize: Float,
        iconName: String,
        label: String,
        accent: Int,
    ): Float {
        PhosphorIconCache.drawIcon(canvas, iconName, x, y - iconSize + 4f, iconSize)
        TextRenderer.drawLabel(canvas, label, x + iconSize + 8f, y, 13f, accent)
        return x + iconSize + 8f + label.length * 7f
    }

    private fun drawPartsPanel(canvas: Canvas, height: Float, snapshot: GameSnapshot) {
        UiDraw.drawPanel(
            canvas,
            Rect.makeXYWH(0f, Layout.STATS_BAR_HEIGHT, Layout.PARTS_PANEL_WIDTH, height - Layout.STATS_BAR_HEIGHT),
            elevation = 1,
        )

        val headerY = Layout.STATS_BAR_HEIGHT + 24f
        PhosphorIconCache.drawIcon(canvas, PhosphorIcons.PARTS, 14f, headerY - 18f, 18f)
        TextRenderer.drawLabel(canvas, "Parts", 38f, headerY, 14f, GruvboxTheme.fg, bold = true)

        PartCatalog.unlockedPartIds().forEachIndexed { index, partId ->
            val rowTop = Layout.PART_LIST_START + index * Layout.PART_ITEM_HEIGHT
            val y = rowTop + 22f
            val runtime = PartCatalog.runtime(partId)
            val def = runtime.definition
            val selected = partId == snapshot.selectedPartId
            val affordable = partId in snapshot.affordablePartIds
            val itemRect = Rect.makeXYWH(6f, rowTop + 2f, Layout.PARTS_PANEL_WIDTH - 12f, Layout.PART_ITEM_HEIGHT - 4f)

            val fillColor = if (affordable) GruvboxTheme.surface2 else GruvboxTheme.surface1
            val strokeColor = when {
                selected -> GruvboxTheme.yellow
                else -> GruvboxTheme.outlineAlpha()
            }
            UiDraw.drawRoundRect(canvas, itemRect, GruvboxTheme.radiusItem, fillColor, strokeColor)

            if (affordable) {
                val stripe = Rect.makeXYWH(itemRect.left, itemRect.top + 4f, 4f, itemRect.height - 8f)
                canvas.drawRect(stripe, affordableStripePaint)
            } else {
                canvas.drawRect(itemRect, dimOverlayPaint)
            }

            val iconArea = Rect.makeXYWH(14f, rowTop + 8f, 36f, Layout.PART_ITEM_HEIGHT - 16f)
            drawPartIcons(
                canvas,
                def.iconName,
                def.type,
                def.category,
                def.cellCount,
                iconArea,
                alpha = if (affordable) 255 else 115,
            )

            val titleColor = if (affordable) GruvboxTheme.fg else GruvboxTheme.fgMuted
            val costColor = if (affordable) GruvboxTheme.green else GruvboxTheme.red
            TextRenderer.drawLabel(canvas, def.title, Layout.PART_TEXT_OFFSET, y, 12f, titleColor)
            TextRenderer.drawLabel(
                canvas,
                "$${formatNumber(runtime.cost)}",
                Layout.PART_TEXT_OFFSET,
                y + 14f,
                11f,
                costColor,
            )
        }
    }

    private fun drawReactorGrid(
        canvas: Canvas,
        width: Float,
        height: Float,
        snapshot: GameSnapshot,
    ) {
        val gridArea = Rect.makeXYWH(
            Layout.gridOriginX(),
            Layout.gridOriginY(),
            width - Layout.gridOriginX(),
            height - Layout.gridOriginY(),
        )
        UiDraw.drawPanel(canvas, gridArea, elevation = 2)

        for (row in 0 until snapshot.rows) {
            for (col in 0 until snapshot.cols) {
                val rect = LayoutEngine.cellRect(row, col, snapshot, width, height)
                val tile = snapshot.tileAt(row, col) ?: continue
                val isHover = row == snapshot.hoverRow && col == snapshot.hoverCol
                val hasPart = tile.partId != null

                val visualState = when {
                    hasPart -> CellVisualState.Filled
                    isHover -> CellVisualState.Hover
                    else -> CellVisualState.Empty
                }
                val def = tile.partId?.let { PartCatalog.definition(it) }
                val accent = def?.let { PartColors.accent(it.type, it.category) }
                UiDraw.drawCell(canvas, rect, visualState, accent)

                if (hasPart && def != null) {
                    val runtime = PartCatalog.runtime(tile.partId!!)
                    val iconName = def.iconName.ifBlank {
                        PhosphorIcons.forCategory(def.category)
                    }
                    drawPartIcons(canvas, iconName, def.type, def.category, def.cellCount, rect)

                    if (runtime.containment > 0.0 && tile.heatContained > 0.0) {
                        val ratio = (tile.heatContained / runtime.containment).coerceIn(0.0, 1.0).toFloat()
                        val heatRect = Rect.makeXYWH(
                            rect.left + 2f,
                            rect.top + rect.height * (1f - ratio),
                            rect.width - 4f,
                            rect.height * ratio,
                        )
                        UiDraw.drawRoundRect(canvas, heatRect, 4f, heatPaint.color, null)
                    }

                    if (def.category == PartCategory.CELL && tile.ticks > 0) {
                        TextRenderer.drawLabel(
                            canvas,
                            tile.ticks.toString(),
                            rect.left + 6f,
                            rect.top + 14f,
                            11f,
                            GruvboxTheme.fg,
                            bold = true,
                        )
                    }
                }
            }
        }
    }

    private fun drawPartIcons(
        canvas: Canvas,
        iconName: String,
        type: String,
        category: PartCategory,
        cellCount: Int,
        bounds: Rect,
        alpha: Int = 255,
    ) {
        val tint = PartColors.iconTint(type, category)
        for (slot in CellIconLayout.slots(cellCount, bounds)) {
            PhosphorIconCache.drawIconTinted(
                canvas,
                iconName,
                slot.rect.left,
                slot.rect.top,
                slot.rect.width,
                tint,
                alpha,
            )
        }
    }
}
