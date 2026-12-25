package com.dan.countdownwallpaper.renderer

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.dan.countdownwallpaper.data.ImageStorageHelper
import com.dan.countdownwallpaper.domain.BorderGeometryCalculator
import com.dan.countdownwallpaper.domain.CountdownCalculator
import com.dan.countdownwallpaper.domain.CountdownStatus
import com.dan.countdownwallpaper.model.BackgroundType
import com.dan.countdownwallpaper.model.BorderLayoutMode
import com.dan.countdownwallpaper.model.CenterTextMode
import com.dan.countdownwallpaper.model.EdgePosition
import com.dan.countdownwallpaper.model.WallpaperConfig
import com.dan.countdownwallpaper.model.WallpaperState
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.max
import kotlin.math.min

class CountdownCanvasRenderer {

    private val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    // Reusable drawing objects to avoid per-frame allocations
    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val scrimPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val activePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val pillBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val pillStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
    }
    private val subTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(200, 255, 255, 255)
    }

    private val fullPath = Path()
    private val activePath = Path()
    private val pathMeasure = PathMeasure()
    private val arcRect = RectF()
    private val pillRect = RectF()
    private val srcRect = Rect()
    private val dstRect = RectF()
    private val tipPos = FloatArray(2)

    private var cachedBgPath: String? = null
    private var cachedBgBitmap: Bitmap? = null
    private var cachedBgWidth: Int = 0
    private var cachedBgHeight: Int = 0

    fun render(
        canvas: Canvas,
        width: Float,
        height: Float,
        density: Float,
        state: WallpaperState,
        now: ZonedDateTime = ZonedDateTime.now(),
        scaleFactor: Float = 1f
    ) {
        if (width <= 0f || height <= 0f) return
        val effectiveDensity = density * scaleFactor
        val config = state.config

        drawBackground(canvas, width, height, config)

        val enabledStatuses = state.events
            .filter { it.isEnabled }
            .sortedBy { it.sortOrder }
            .map { CountdownCalculator.compute(it, now, config.drainMode) }

        if (enabledStatuses.isNotEmpty()) {
            when (config.layoutMode) {
                BorderLayoutMode.CONCENTRIC -> drawConcentricBorders(
                    canvas = canvas,
                    width = width,
                    height = height,
                    density = effectiveDensity,
                    config = config,
                    statuses = enabledStatuses
                )
                BorderLayoutMode.PER_EDGE -> drawPerEdgeBorders(
                    canvas = canvas,
                    width = width,
                    height = height,
                    density = effectiveDensity,
                    config = config,
                    statuses = enabledStatuses
                )
            }
        }

        if (config.centerTextMode != CenterTextMode.HIDDEN && enabledStatuses.isNotEmpty()) {
            drawCenterOverlay(
                canvas = canvas,
                width = width,
                height = height,
                density = effectiveDensity,
                config = config,
                statuses = enabledStatuses
            )
        }
    }

    private fun drawBackground(
        canvas: Canvas,
        width: Float,
        height: Float,
        config: WallpaperConfig
    ) {
        when (config.backgroundType) {
            BackgroundType.SOLID -> {
                bgPaint.shader = null
                bgPaint.color = config.backgroundColorArgb.toInt()
                canvas.drawRect(0f, 0f, width, height, bgPaint)
            }
            BackgroundType.GRADIENT -> {
                bgPaint.shader = LinearGradient(
                    0f, 0f, width * 0.4f, height,
                    config.backgroundColorArgb.toInt(),
                    config.gradientEndColorArgb.toInt(),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, width, height, bgPaint)
                bgPaint.shader = null
            }
            BackgroundType.IMAGE -> {
                val bmp = resolveBackgroundBitmap(config.backgroundImagePath, width.toInt(), height.toInt())
                if (bmp != null && !bmp.isRecycled) {
                    drawCenterCropBitmap(canvas, bmp, width, height)
                    val dimAlpha = (config.backgroundDimAlpha.coerceIn(0f, 0.9f) * 255).toInt()
                    if (dimAlpha > 0) {
                        scrimPaint.color = Color.argb(dimAlpha, 0, 0, 0)
                        canvas.drawRect(0f, 0f, width, height, scrimPaint)
                    }
                } else {
                    bgPaint.shader = null
                    bgPaint.color = config.backgroundColorArgb.toInt()
                    canvas.drawRect(0f, 0f, width, height, bgPaint)
                }
            }
        }
    }

    private fun drawCenterCropBitmap(canvas: Canvas, bitmap: Bitmap, viewW: Float, viewH: Float) {
        val bw = bitmap.width.toFloat()
        val bh = bitmap.height.toFloat()
        val scale = max(viewW / bw, viewH / bh)
        val scaledW = bw * scale
        val scaledH = bh * scale
        val dx = (viewW - scaledW) / 2f
        val dy = (viewH - scaledH) / 2f
        srcRect.set(0, 0, bitmap.width, bitmap.height)
        dstRect.set(dx, dy, dx + scaledW, dy + scaledH)
        canvas.drawBitmap(bitmap, srcRect, dstRect, bgPaint)
    }

    private fun resolveBackgroundBitmap(path: String?, reqW: Int, reqH: Int): Bitmap? {
        if (path.isNullOrBlank()) {
            releaseBitmap()
            return null
        }
        val current = cachedBgBitmap
        if (cachedBgPath == path && current != null && !current.isRecycled &&
            cachedBgWidth == reqW && cachedBgHeight == reqH
        ) {
            return current
        }
        releaseBitmap()
        val loaded = ImageStorageHelper.loadScaledBitmap(path, reqW, reqH)
        cachedBgPath = path
        cachedBgBitmap = loaded
        cachedBgWidth = reqW
        cachedBgHeight = reqH
        return loaded
    }

    private fun drawConcentricBorders(
        canvas: Canvas,
        width: Float,
        height: Float,
        density: Float,
        config: WallpaperConfig,
        statuses: List<CountdownStatus>
    ) {
        val strokePx = config.borderWidthDp * density
        val gapPx = config.borderGapDp * density
        val cornerPx = config.cornerRadiusDp * density
        val outerMarginPx = 5f * density

        statuses.forEachIndexed { index, status ->
            val layer = BorderGeometryCalculator.computeConcentricLayer(
                width = width,
                height = height,
                layerIndex = index,
                strokeWidthPx = strokePx,
                gapPx = gapPx,
                baseCornerRadiusPx = cornerPx,
                outerMarginPx = outerMarginPx
            )
            if (!layer.isValid) return@forEachIndexed

            buildTopCenterClockwiseRoundRectPath(
                path = fullPath,
                left = layer.left,
                top = layer.top,
                right = layer.right,
                bottom = layer.bottom,
                radius = layer.cornerRadiusPx
            )

            val eventColor = status.event.colorArgb.toInt()

            if (config.showUnfilledTrack) {
                trackPaint.strokeWidth = strokePx
                trackPaint.color = withAlpha(eventColor, 38)
                canvas.drawPath(fullPath, trackPaint)
            }

            pathMeasure.setPath(fullPath, false)
            val totalLen = pathMeasure.length
            val activeLen = totalLen * status.remainingFraction

            if (activeLen > 0.5f) {
                activePath.reset()
                pathMeasure.getSegment(0f, activeLen, activePath, true)

                if (config.glowEnabled) {
                    drawGlowingPath(canvas, activePath, eventColor, strokePx)
                }

                activePaint.strokeWidth = strokePx
                activePaint.color = eventColor
                canvas.drawPath(activePath, activePaint)

                // Highlight dot at the moving tip
                if (pathMeasure.getPosTan(activeLen, tipPos, null)) {
                    dotPaint.color = Color.WHITE
                    canvas.drawCircle(tipPos[0], tipPos[1], strokePx * 0.42f, dotPaint)

                    if (config.showEdgeLabels && statuses.size <= 5) {
                        val label = "${status.event.title.take(10)} · ${status.remainingDays}d"
                        drawCompactPill(
                            canvas = canvas,
                            text = label,
                            anchorX = tipPos[0],
                            anchorY = tipPos[1],
                            accentColor = eventColor,
                            density = density,
                            boundsW = width,
                            boundsH = height,
                            insetPadding = layer.left + strokePx * 2f
                        )
                    }
                }
            }
        }
    }

    private fun drawPerEdgeBorders(
        canvas: Canvas,
        width: Float,
        height: Float,
        density: Float,
        config: WallpaperConfig,
        statuses: List<CountdownStatus>
    ) {
        val strokePx = config.borderWidthDp * density
        val gapPx = config.borderGapDp * density
        val cornerPadPx = max(config.cornerRadiusDp * density, 16f * density)
        val outerMarginPx = 3f * density

        val grouped = statuses.groupBy { it.event.edgePosition }

        grouped.forEach { (edge, edgeStatuses) ->
            edgeStatuses.forEachIndexed { layerIdx, status ->
                val seg = BorderGeometryCalculator.computeEdgeSegment(
                    width = width,
                    height = height,
                    edge = edge,
                    layerIndex = layerIdx,
                    strokeWidthPx = strokePx,
                    gapPx = gapPx,
                    cornerPaddingPx = cornerPadPx,
                    fraction = status.remainingFraction,
                    outerMarginPx = outerMarginPx
                )

                val eventColor = status.event.colorArgb.toInt()

                if (config.showUnfilledTrack) {
                    trackPaint.strokeWidth = strokePx
                    trackPaint.color = withAlpha(eventColor, 42)
                    canvas.drawLine(
                        seg.trackStartX, seg.trackStartY,
                        seg.trackEndX, seg.trackEndY,
                        trackPaint
                    )
                }

                if (status.remainingFraction > 0.002f) {
                    if (config.glowEnabled) {
                        drawGlowingLine(
                            canvas,
                            seg.activeStartX, seg.activeStartY,
                            seg.activeEndX, seg.activeEndY,
                            eventColor,
                            strokePx
                        )
                    }

                    activePaint.strokeWidth = strokePx
                    activePaint.color = eventColor
                    canvas.drawLine(
                        seg.activeStartX, seg.activeStartY,
                        seg.activeEndX, seg.activeEndY,
                        activePaint
                    )

                    dotPaint.color = Color.WHITE
                    canvas.drawCircle(seg.activeEndX, seg.activeEndY, strokePx * 0.42f, dotPaint)

                    if (config.showEdgeLabels) {
                        val label = "${status.event.title.take(10)} · ${status.remainingDays}d"
                        val offset = strokePx * 2.4f
                        val labelX = when (edge) {
                            EdgePosition.LEFT -> seg.activeEndX + offset * 2.2f
                            EdgePosition.RIGHT -> seg.activeEndX - offset * 2.2f
                            else -> seg.activeEndX
                        }
                        val labelY = when (edge) {
                            EdgePosition.TOP -> seg.activeEndY + offset * 1.4f
                            EdgePosition.BOTTOM -> seg.activeEndY - offset * 1.4f
                            else -> seg.activeEndY
                        }
                        drawCompactPill(
                            canvas = canvas,
                            text = label,
                            anchorX = labelX,
                            anchorY = labelY,
                            accentColor = eventColor,
                            density = density,
                            boundsW = width,
                            boundsH = height,
                            insetPadding = 12f * density
                        )
                    }
                }
            }
        }
    }

    private fun drawCenterOverlay(
        canvas: Canvas,
        width: Float,
        height: Float,
        density: Float,
        config: WallpaperConfig,
        statuses: List<CountdownStatus>
    ) {
        val centerX = width / 2f
        val centerY = height * config.centerVerticalBias.coerceIn(0.2f, 0.8f)

        when (config.centerTextMode) {
            CenterTextMode.HIDDEN -> return
            CenterTextMode.PRIMARY_ONLY -> {
                val primary = statuses.first()
                val primaryColor = primary.event.colorArgb.toInt()
                val isLightBg = config.backgroundType != BackgroundType.IMAGE &&
                    isColorLight(config.backgroundColorArgb.toInt())
                val mainTextColor = if (isLightBg) Color.rgb(15, 23, 42) else Color.WHITE
                val metaTextColor = if (isLightBg) Color.argb(180, 15, 23, 42) else Color.argb(190, 255, 255, 255)
                val shadowColor = if (isLightBg) Color.TRANSPARENT else Color.argb(140, 0, 0, 0)

                textPaint.textAlign = Paint.Align.CENTER
                textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textPaint.textSize = 68f * density
                textPaint.color = mainTextColor
                textPaint.setShadowLayer(12f * density, 0f, 3f * density, shadowColor)
                canvas.drawText(primary.remainingDays.toString(), centerX, centerY, textPaint)

                subTextPaint.textAlign = Paint.Align.CENTER
                subTextPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                subTextPaint.textSize = 18f * density
                subTextPaint.color = primaryColor
                subTextPaint.setShadowLayer(6f * density, 0f, 2f * density, shadowColor)
                val subtitle = if (primary.isCompleted) {
                    "Đã đến ${primary.event.title}!"
                } else {
                    "ngày đến ${primary.event.title}"
                }
                canvas.drawText(subtitle, centerX, centerY + 28f * density, subTextPaint)

                subTextPaint.typeface = Typeface.DEFAULT
                subTextPaint.textSize = 13f * density
                subTextPaint.color = metaTextColor
                val pct = (primary.remainingFraction * 100).toInt()
                val meta = "${primary.effectiveTargetDate.format(dateFormatter)}  •  Còn $pct% (${primary.remainingDays}/${primary.totalDays} ngày)"
                canvas.drawText(meta, centerX, centerY + 50f * density, subTextPaint)
                textPaint.clearShadowLayer()
                subTextPaint.clearShadowLayer()
            }
            CenterTextMode.ACTIVE_LIST -> {
                val visibleList = statuses.take(5)
                val rowHeight = 44f * density
                val cardPaddingV = 14f * density
                val cardPaddingH = 18f * density
                val cardWidth = min(width * 0.76f, 320f * density)
                val cardHeight = visibleList.size * rowHeight + cardPaddingV * 2f

                val left = centerX - cardWidth / 2f
                val top = centerY - cardHeight / 2f
                pillRect.set(left, top, left + cardWidth, top + cardHeight)

                pillBgPaint.color = Color.argb(128, 10, 14, 26)
                canvas.drawRoundRect(pillRect, 20f * density, 20f * density, pillBgPaint)

                pillStrokePaint.strokeWidth = 1f * density
                pillStrokePaint.color = Color.argb(50, 255, 255, 255)
                canvas.drawRoundRect(pillRect, 20f * density, 20f * density, pillStrokePaint)

                visibleList.forEachIndexed { idx, status ->
                    val rowCenterY = top + cardPaddingV + rowHeight * idx + rowHeight / 2f
                    val dotX = left + cardPaddingH + 5f * density
                    val colorInt = status.event.colorArgb.toInt()

                    dotPaint.color = colorInt
                    canvas.drawCircle(dotX, rowCenterY, 5.5f * density, dotPaint)

                    // Title
                    textPaint.textAlign = Paint.Align.LEFT
                    textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    textPaint.textSize = 14.5f * density
                    textPaint.color = Color.WHITE
                    val titleText = status.event.title.take(18)
                    canvas.drawText(titleText, dotX + 14f * density, rowCenterY - 2f * density, textPaint)

                    // Target date + %
                    subTextPaint.textAlign = Paint.Align.LEFT
                    subTextPaint.typeface = Typeface.DEFAULT
                    subTextPaint.textSize = 11f * density
                    subTextPaint.color = Color.argb(170, 255, 255, 255)
                    val pct = (status.remainingFraction * 100).toInt()
                    canvas.drawText(
                        "${status.effectiveTargetDate.format(dateFormatter)} · $pct%",
                        dotX + 14f * density,
                        rowCenterY + 13f * density,
                        subTextPaint
                    )

                    // Remaining days right-aligned
                    textPaint.textAlign = Paint.Align.RIGHT
                    textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    textPaint.textSize = 17f * density
                    textPaint.color = colorInt
                    val daysLabel = if (status.isCompleted) "Hôm nay" else "${status.remainingDays}d"
                    canvas.drawText(daysLabel, left + cardWidth - cardPaddingH, rowCenterY + 5f * density, textPaint)
                }
            }
        }
    }

    private fun drawGlowingPath(canvas: Canvas, path: Path, color: Int, baseStrokePx: Float) {
        val passes = arrayOf(
            Pair(3.0f, 22),
            Pair(2.0f, 48),
            Pair(1.4f, 88)
        )
        for ((mult, alpha) in passes) {
            glowPaint.strokeWidth = baseStrokePx * mult
            glowPaint.color = withAlpha(color, alpha)
            canvas.drawPath(path, glowPaint)
        }
    }

    private fun drawGlowingLine(
        canvas: Canvas,
        x1: Float, y1: Float, x2: Float, y2: Float,
        color: Int,
        baseStrokePx: Float
    ) {
        val passes = arrayOf(
            Pair(3.0f, 22),
            Pair(2.0f, 48),
            Pair(1.4f, 88)
        )
        for ((mult, alpha) in passes) {
            glowPaint.strokeWidth = baseStrokePx * mult
            glowPaint.color = withAlpha(color, alpha)
            canvas.drawLine(x1, y1, x2, y2, glowPaint)
        }
    }

    private fun drawCompactPill(
        canvas: Canvas,
        text: String,
        anchorX: Float,
        anchorY: Float,
        accentColor: Int,
        density: Float,
        boundsW: Float,
        boundsH: Float,
        insetPadding: Float
    ) {
        subTextPaint.textAlign = Paint.Align.CENTER
        subTextPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        subTextPaint.textSize = 10.5f * density
        subTextPaint.color = Color.WHITE

        val textW = subTextPaint.measureText(text)
        val padH = 8f * density
        val padV = 4f * density
        val pillW = textW + padH * 2f
        val pillH = 14f * density + padV * 2f

        val safeMargin = max(insetPadding, 8f * density)
        val cx = anchorX.coerceIn(safeMargin + pillW / 2f, max(safeMargin + pillW / 2f, boundsW - safeMargin - pillW / 2f))
        val cy = anchorY.coerceIn(safeMargin + pillH / 2f, max(safeMargin + pillH / 2f, boundsH - safeMargin - pillH / 2f))

        pillRect.set(cx - pillW / 2f, cy - pillH / 2f, cx + pillW / 2f, cy + pillH / 2f)
        pillBgPaint.color = Color.argb(185, 12, 16, 28)
        canvas.drawRoundRect(pillRect, pillH / 2f, pillH / 2f, pillBgPaint)

        pillStrokePaint.strokeWidth = 1f * density
        pillStrokePaint.color = withAlpha(accentColor, 200)
        canvas.drawRoundRect(pillRect, pillH / 2f, pillH / 2f, pillStrokePaint)

        val baseline = cy - (subTextPaint.descent() + subTextPaint.ascent()) / 2f
        canvas.drawText(text, cx, baseline, subTextPaint)
    }

    private fun buildTopCenterClockwiseRoundRectPath(
        path: Path,
        left: Float,
        top: Float,
        right: Float,
        bottom: Float,
        radius: Float
    ) {
        path.reset()
        val r = radius.coerceIn(0f, min(right - left, bottom - top) / 2f)
        val midX = (left + right) / 2f

        path.moveTo(midX, top)
        path.lineTo(right - r, top)
        if (r > 0f) {
            arcRect.set(right - 2 * r, top, right, top + 2 * r)
            path.arcTo(arcRect, -90f, 90f, false)
        }
        path.lineTo(right, bottom - r)
        if (r > 0f) {
            arcRect.set(right - 2 * r, bottom - 2 * r, right, bottom)
            path.arcTo(arcRect, 0f, 90f, false)
        }
        path.lineTo(left + r, bottom)
        if (r > 0f) {
            arcRect.set(left, bottom - 2 * r, left + 2 * r, bottom)
            path.arcTo(arcRect, 90f, 90f, false)
        }
        path.lineTo(left, top + r)
        if (r > 0f) {
            arcRect.set(left, top, left + 2 * r, top + 2 * r)
            path.arcTo(arcRect, 180f, 90f, false)
        }
        path.lineTo(midX, top)
    }

    private fun isColorLight(color: Int): Boolean {
        val luminance = (0.299 * Color.red(color) + 0.587 * Color.green(color) + 0.114 * Color.blue(color)) / 255.0
        return luminance > 0.65
    }

    private fun withAlpha(color: Int, alpha: Int): Int {
        return Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))
    }

    fun releaseBitmap() {
        cachedBgBitmap?.let {
            if (!it.isRecycled) it.recycle()
        }
        cachedBgBitmap = null
        cachedBgPath = null
    }
}
