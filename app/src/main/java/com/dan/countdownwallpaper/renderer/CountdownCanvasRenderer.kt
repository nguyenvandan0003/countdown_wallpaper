package com.dan.countdownwallpaper.renderer

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.RadialGradient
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
import com.dan.countdownwallpaper.model.BorderSortOrder
import com.dan.countdownwallpaper.model.CenterTextMode
import com.dan.countdownwallpaper.model.CountdownPresets
import com.dan.countdownwallpaper.model.EdgePosition
import com.dan.countdownwallpaper.model.WallpaperConfig
import com.dan.countdownwallpaper.model.WallpaperState
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.max
import kotlin.math.min

class CountdownCanvasRenderer {

    data class EventHitBox(
        val eventId: String,
        val rect: RectF
    )

    private val eventHitBoxes = mutableListOf<EventHitBox>()

    fun findEventAt(x: Float, y: Float): String? {
        return eventHitBoxes.firstOrNull { it.rect.contains(x, y) }?.eventId
    }

    private val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    private val lightTypeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
    private val thinTypeface = Typeface.create("sans-serif-thin", Typeface.NORMAL)
    private val mediumTypeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
    private val regularTypeface = Typeface.create("sans-serif", Typeface.NORMAL)

    // Reusable drawing objects to minimize per-frame allocations
    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val ambientPaint = Paint(Paint.ANTI_ALIAS_FLAG)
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
    private val specularPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val pillBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val pillStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val subTextPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    private val fullPath = Path()
    private val activePath = Path()
    private val pathMeasure = PathMeasure()
    private val arcRect = RectF()
    private val barRect = RectF()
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
        eventHitBoxes.clear()
        val effectiveDensity = density * scaleFactor
        val config = state.config

        val enabledStatuses = state.events
            .filter { it.isEnabled }
            .sortedBy { it.sortOrder }
            .map { CountdownCalculator.compute(it, now, config.drainMode) }

        val borderOrderedStatuses = when (config.borderSortOrder) {
            BorderSortOrder.LONGEST_OUTSIDE -> enabledStatuses.sortedWith(
                compareByDescending<CountdownStatus> { it.remainingFraction }
                    .thenByDescending { it.remainingDays }
                    .thenBy { it.event.sortOrder }
            )
            BorderSortOrder.SHORTEST_OUTSIDE -> enabledStatuses.sortedWith(
                compareBy<CountdownStatus> { it.remainingFraction }
                    .thenBy { it.remainingDays }
                    .thenBy { it.event.sortOrder }
            )
            BorderSortOrder.MANUAL -> enabledStatuses
        }

        val isLightBg = config.backgroundType != BackgroundType.IMAGE &&
            isColorLight(config.backgroundColorArgb.toInt())

        drawBackground(canvas, width, height, config, enabledStatuses, isLightBg)

        if (borderOrderedStatuses.isNotEmpty()) {
            when (config.layoutMode) {
                BorderLayoutMode.CONCENTRIC -> drawConcentricBorders(
                    canvas = canvas,
                    width = width,
                    height = height,
                    density = effectiveDensity,
                    config = config,
                    statuses = borderOrderedStatuses,
                    isLightBg = isLightBg
                )
                BorderLayoutMode.PER_EDGE -> drawPerEdgeBorders(
                    canvas = canvas,
                    width = width,
                    height = height,
                    density = effectiveDensity,
                    config = config,
                    statuses = borderOrderedStatuses,
                    isLightBg = isLightBg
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
                statuses = enabledStatuses,
                isLightBg = isLightBg
            )
        }
    }

    private fun drawBackground(
        canvas: Canvas,
        width: Float,
        height: Float,
        config: WallpaperConfig,
        statuses: List<CountdownStatus>,
        isLightBg: Boolean
    ) {
        when (config.backgroundType) {
            BackgroundType.SOLID -> {
                bgPaint.shader = null
                bgPaint.color = config.backgroundColorArgb.toInt()
                canvas.drawRect(0f, 0f, width, height, bgPaint)
                drawAmbientAurora(canvas, width, height, statuses, isLightBg, subtle = true)
            }
            BackgroundType.GRADIENT -> {
                val startC = config.backgroundColorArgb.toInt()
                val endC = config.gradientEndColorArgb.toInt()
                val midC = config.gradientMidColorArgb?.toInt()
                bgPaint.shader = if (midC != null) {
                    LinearGradient(
                        0f, 0f, width * 0.45f, height,
                        intArrayOf(startC, midC, endC),
                        floatArrayOf(0f, 0.52f, 1f),
                        Shader.TileMode.CLAMP
                    )
                } else {
                    LinearGradient(
                        0f, 0f, width * 0.45f, height,
                        startC, endC,
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(0f, 0f, width, height, bgPaint)
                bgPaint.shader = null
                drawAmbientAurora(canvas, width, height, statuses, isLightBg, subtle = false)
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
                    drawAmbientAurora(canvas, width, height, statuses, isLightBg, subtle = false)
                }
            }
        }
    }

    /**
     * Casts ultra-soft ambient radial light pools tinted by the top 2 active countdown events
     * to create a refined, atmospheric Minimal Editorial depth without clutter.
     */
    private fun drawAmbientAurora(
        canvas: Canvas,
        width: Float,
        height: Float,
        statuses: List<CountdownStatus>,
        isLightBg: Boolean,
        subtle: Boolean
    ) {
        if (statuses.isEmpty()) return

        val baseAlpha = when {
            isLightBg && subtle -> 14
            isLightBg -> 22
            subtle -> 18
            else -> 32
        }

        val primaryColor = statuses.first().event.colorArgb.toInt()
        val r1 = max(width, height) * 0.58f
        ambientPaint.shader = RadialGradient(
            width * 0.85f,
            height * 0.18f,
            r1,
            intArrayOf(
                withAlpha(primaryColor, baseAlpha),
                withAlpha(primaryColor, baseAlpha / 3),
                Color.TRANSPARENT
            ),
            floatArrayOf(0f, 0.45f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, width, height, ambientPaint)

        val secondaryColor = (statuses.getOrNull(1)?.event?.colorArgb
            ?: CountdownPresets.companionGradientColor(statuses.first().event.colorArgb)).toInt()
        val r2 = max(width, height) * 0.54f
        ambientPaint.shader = RadialGradient(
            width * 0.14f,
            height * 0.80f,
            r2,
            intArrayOf(
                withAlpha(secondaryColor, (baseAlpha * 0.85f).toInt()),
                withAlpha(secondaryColor, (baseAlpha * 0.25f).toInt()),
                Color.TRANSPARENT
            ),
            floatArrayOf(0f, 0.45f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, width, height, ambientPaint)
        ambientPaint.shader = null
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
        statuses: List<CountdownStatus>,
        isLightBg: Boolean
    ) {
        val strokePx = config.borderWidthDp * density
        val gapPx = config.borderGapDp * density
        val cornerPx = config.cornerRadiusDp * density
        val outerMarginPx = 2.5f * density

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
            val companionColor = CountdownPresets.companionGradientColor(status.event.colorArgb).toInt()

            // Hairline unfilled rail for refined contrast
            if (config.showUnfilledTrack) {
                trackPaint.strokeWidth = max(1f * density, strokePx * 0.28f)
                trackPaint.color = if (isLightBg) {
                    withAlpha(eventColor, 34)
                } else {
                    withAlpha(Color.WHITE, 26)
                }
                canvas.drawPath(fullPath, trackPaint)
            }

            pathMeasure.setPath(fullPath, false)
            val totalLen = pathMeasure.length
            val activeLen = totalLen * status.remainingFraction

            if (activeLen > 0.5f) {
                activePath.reset()
                pathMeasure.getSegment(0f, activeLen, activePath, true)

                val borderShader = LinearGradient(
                    layer.left, layer.top, layer.right, layer.bottom,
                    companionColor, eventColor, Shader.TileMode.CLAMP
                )

                if (config.glowEnabled && !isLightBg) {
                    val tightFlush = config.borderGapDp <= 0.5f
                    drawRefinedGlowPath(canvas, activePath, eventColor, strokePx, tightFlush)
                }

                activePaint.strokeWidth = strokePx
                activePaint.shader = borderShader
                canvas.drawPath(activePath, activePaint)
                activePaint.shader = null

                // Subtle specular inner sheen on dark backgrounds
                if (!isLightBg) {
                    specularPaint.strokeWidth = max(0.8f * density, strokePx * 0.24f)
                    specularPaint.color = Color.argb(72, 255, 255, 255)
                    canvas.drawPath(activePath, specularPaint)
                }

                // Comet-head luminous tip
                if (pathMeasure.getPosTan(activeLen, tipPos, null)) {
                    drawCometTip(
                        canvas = canvas,
                        x = tipPos[0],
                        y = tipPos[1],
                        accentColor = eventColor,
                        strokePx = strokePx,
                        glowEnabled = config.glowEnabled && !isLightBg,
                        isLightBg = isLightBg
                    )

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
                            insetPadding = layer.left + strokePx * 2.2f,
                            isLightBg = isLightBg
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
        statuses: List<CountdownStatus>,
        isLightBg: Boolean
    ) {
        val strokePx = config.borderWidthDp * density
        val gapPx = config.borderGapDp * density
        val cornerPadPx = max(config.cornerRadiusDp * density, 18f * density)
        val outerMarginPx = 2.5f * density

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
                val companionColor = CountdownPresets.companionGradientColor(status.event.colorArgb).toInt()

                if (config.showUnfilledTrack) {
                    trackPaint.strokeWidth = max(1f * density, strokePx * 0.28f)
                    trackPaint.color = if (isLightBg) {
                        withAlpha(eventColor, 34)
                    } else {
                        withAlpha(Color.WHITE, 26)
                    }
                    canvas.drawLine(
                        seg.trackStartX, seg.trackStartY,
                        seg.trackEndX, seg.trackEndY,
                        trackPaint
                    )
                }

                if (status.remainingFraction > 0.002f) {
                    if (config.glowEnabled && !isLightBg) {
                        drawRefinedGlowLine(
                            canvas,
                            seg.activeStartX, seg.activeStartY,
                            seg.activeEndX, seg.activeEndY,
                            eventColor,
                            strokePx
                        )
                    }

                    activePaint.strokeWidth = strokePx
                    activePaint.shader = LinearGradient(
                        seg.activeStartX, seg.activeStartY,
                        seg.activeEndX, seg.activeEndY,
                        companionColor, eventColor, Shader.TileMode.CLAMP
                    )
                    canvas.drawLine(
                        seg.activeStartX, seg.activeStartY,
                        seg.activeEndX, seg.activeEndY,
                        activePaint
                    )
                    activePaint.shader = null

                    if (!isLightBg) {
                        specularPaint.strokeWidth = max(0.8f * density, strokePx * 0.24f)
                        specularPaint.color = Color.argb(72, 255, 255, 255)
                        canvas.drawLine(
                            seg.activeStartX, seg.activeStartY,
                            seg.activeEndX, seg.activeEndY,
                            specularPaint
                        )
                    }

                    drawCometTip(
                        canvas = canvas,
                        x = seg.activeEndX,
                        y = seg.activeEndY,
                        accentColor = eventColor,
                        strokePx = strokePx,
                        glowEnabled = config.glowEnabled && !isLightBg,
                        isLightBg = isLightBg
                    )

                    if (config.showEdgeLabels) {
                        val label = "${status.event.title.take(10)} · ${status.remainingDays}d"
                        val offset = strokePx * 2.5f
                        val labelX = when (edge) {
                            EdgePosition.LEFT -> seg.activeEndX + offset * 2.4f
                            EdgePosition.RIGHT -> seg.activeEndX - offset * 2.4f
                            else -> seg.activeEndX
                        }
                        val labelY = when (edge) {
                            EdgePosition.TOP -> seg.activeEndY + offset * 1.6f
                            EdgePosition.BOTTOM -> seg.activeEndY - offset * 1.6f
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
                            insetPadding = 14f * density,
                            isLightBg = isLightBg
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
        statuses: List<CountdownStatus>,
        isLightBg: Boolean
    ) {
        val centerX = width / 2f
        val centerY = height * config.centerVerticalBias.coerceIn(0.22f, 0.78f)
        val primaryInk = if (isLightBg) Color.rgb(15, 23, 42) else Color.WHITE
        val secondaryInk = if (isLightBg) Color.argb(150, 15, 23, 42) else Color.argb(165, 255, 255, 255)
        val subtleDivider = if (isLightBg) Color.argb(30, 15, 23, 42) else Color.argb(32, 255, 255, 255)

        // Soft feathered radial scrim behind text only when using an image background
        if (config.backgroundType == BackgroundType.IMAGE) {
            val scrimRadius = min(width, height) * 0.48f
            ambientPaint.shader = RadialGradient(
                centerX, centerY, scrimRadius,
                intArrayOf(Color.argb(110, 0, 0, 0), Color.TRANSPARENT),
                floatArrayOf(0.25f, 1f),
                Shader.TileMode.CLAMP
            )
            canvas.drawCircle(centerX, centerY, scrimRadius, ambientPaint)
            ambientPaint.shader = null
        }

        when (config.centerTextMode) {
            CenterTextMode.HIDDEN -> return
            CenterTextMode.PRIMARY_ONLY -> {
                val primary = statuses.first()
                val accentColor = primary.event.colorArgb.toInt()
                val companionColor = CountdownPresets.companionGradientColor(primary.event.colorArgb).toInt()

                // Sculpted large editorial day number
                val numSize = 86f * density
                textPaint.textAlign = Paint.Align.CENTER
                textPaint.typeface = thinTypeface
                textPaint.letterSpacing = -0.04f
                textPaint.textSize = numSize
                textPaint.shader = LinearGradient(
                    centerX, centerY - numSize * 0.8f,
                    centerX, centerY + numSize * 0.1f,
                    primaryInk,
                    withAlpha(primaryInk, 185),
                    Shader.TileMode.CLAMP
                )
                canvas.drawText(primary.remainingDays.toString(), centerX, centerY, textPaint)
                textPaint.shader = null
                textPaint.letterSpacing = 0f

                // Tracked-out uppercase label
                subTextPaint.textAlign = Paint.Align.CENTER
                subTextPaint.typeface = mediumTypeface
                subTextPaint.letterSpacing = 0.18f
                subTextPaint.textSize = 11.5f * density
                subTextPaint.color = accentColor
                val label = if (primary.isCompleted) {
                    "HÔM NAY · ${primary.event.title.uppercase()}"
                } else {
                    "NGÀY ĐẾN ${primary.event.title.uppercase()}"
                }
                canvas.drawText(label, centerX, centerY + 26f * density, subTextPaint)
                subTextPaint.letterSpacing = 0f

                // Minimal horizontal accent hairline
                val lineHalfW = 24f * density
                dividerPaint.strokeWidth = 2f * density
                dividerPaint.shader = LinearGradient(
                    centerX - lineHalfW, 0f, centerX + lineHalfW, 0f,
                    companionColor, accentColor, Shader.TileMode.CLAMP
                )
                canvas.drawLine(
                    centerX - lineHalfW, centerY + 40f * density,
                    centerX + lineHalfW, centerY + 40f * density,
                    dividerPaint
                )
                dividerPaint.shader = null

                // Delicate date & percentage metadata
                subTextPaint.typeface = regularTypeface
                subTextPaint.textSize = 11.5f * density
                subTextPaint.color = secondaryInk
                val pct = (primary.remainingFraction * 100).toInt()
                val meta = "${primary.effectiveTargetDate.format(dateFormatter)}  ·  $pct%"
                canvas.drawText(meta, centerX, centerY + 60f * density, subTextPaint)

                eventHitBoxes.add(
                    EventHitBox(
                        eventId = primary.event.id,
                        rect = RectF(
                            centerX - 130f * density,
                            centerY - 90f * density,
                            centerX + 130f * density,
                            centerY + 72f * density
                        )
                    )
                )
            }
            CenterTextMode.ACTIVE_LIST -> {
                val visibleList = statuses.take(5)
                val borderDepth = if (config.layoutMode == BorderLayoutMode.CONCENTRIC) {
                    (2.5f + (statuses.size * (config.borderWidthDp + config.borderGapDp))) * density
                } else {
                    16f * density
                }
                val safeHorizontalPad = max(24f * density, borderDepth + 14f * density)
                val maxSafeWidth = max(160f * density, width - safeHorizontalPad * 2f)
                val blockWidth = min(maxSafeWidth, 320f * density)
                val left = centerX - blockWidth / 2f
                val tileGap = 10f * density

                val hero = visibleList.first()
                val secondaries = visibleList.drop(1)
                val heroHeight = 88f * density
                val gridRows = if (secondaries.isEmpty()) 0 else (secondaries.size + 1) / 2
                val miniTileHeight = 76f * density
                val totalHeight = heroHeight +
                    (if (gridRows > 0) tileGap + gridRows * miniTileHeight + (gridRows - 1) * tileGap else 0f)
                val startY = centerY - totalHeight / 2f

                // 1) Hero Bento Frosted Glass Tile
                eventHitBoxes.add(
                    EventHitBox(
                        eventId = hero.event.id,
                        rect = RectF(left, startY, left + blockWidth, startY + heroHeight)
                    )
                )
                drawHeroBentoTile(
                    canvas = canvas,
                    left = left,
                    top = startY,
                    width = blockWidth,
                    height = heroHeight,
                    density = density,
                    status = hero,
                    isLightBg = isLightBg
                )

                // 2) 2-Column Frosted Glass Bento Grid for remaining events
                if (secondaries.isNotEmpty()) {
                    val gridTop = startY + heroHeight + tileGap
                    val halfWidth = (blockWidth - tileGap) / 2f

                    secondaries.forEachIndexed { idx, status ->
                        val row = idx / 2
                        val col = idx % 2
                        val isLastOdd = (idx == secondaries.lastIndex) && (secondaries.size % 2 == 1)
                        val tileW = if (isLastOdd) blockWidth else halfWidth
                        val tileX = if (isLastOdd) left else left + col * (halfWidth + tileGap)
                        val tileY = gridTop + row * (miniTileHeight + tileGap)

                        eventHitBoxes.add(
                            EventHitBox(
                                eventId = status.event.id,
                                rect = RectF(tileX, tileY, tileX + tileW, tileY + miniTileHeight)
                            )
                        )
                        drawMiniBentoTile(
                            canvas = canvas,
                            left = tileX,
                            top = tileY,
                            width = tileW,
                            height = miniTileHeight,
                            density = density,
                            status = status,
                            isLightBg = isLightBg
                        )
                    }
                }
            }
        }
    }

    private fun drawGlassBentoSurface(
        canvas: Canvas,
        left: Float,
        top: Float,
        width: Float,
        height: Float,
        cornerRadius: Float,
        accentColor: Int,
        density: Float,
        isLightBg: Boolean
    ) {
        pillRect.set(left, top, left + width, top + height)

        // Base frosted translucent glass fill
        pillBgPaint.shader = LinearGradient(
            left, top, left + width, top + height,
            if (isLightBg) Color.argb(175, 255, 255, 255) else Color.argb(30, 255, 255, 255),
            if (isLightBg) Color.argb(115, 255, 255, 255) else Color.argb(12, 255, 255, 255),
            Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(pillRect, cornerRadius, cornerRadius, pillBgPaint)
        pillBgPaint.shader = null

        // Subtle tinted corner glow inside the glass tile
        canvas.save()
        activePath.reset()
        activePath.addRoundRect(pillRect, cornerRadius, cornerRadius, Path.Direction.CW)
        canvas.clipPath(activePath)
        ambientPaint.shader = RadialGradient(
            left + width * 0.12f,
            top + height * 0.15f,
            max(width, height) * 0.72f,
            intArrayOf(
                withAlpha(accentColor, if (isLightBg) 28 else 42),
                Color.TRANSPARENT
            ),
            floatArrayOf(0f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(pillRect, ambientPaint)
        ambientPaint.shader = null
        canvas.restore()

        // Crisp specular glass border rim
        pillStrokePaint.strokeWidth = 0.9f * density
        pillStrokePaint.shader = LinearGradient(
            left, top, left + width, top + height,
            if (isLightBg) Color.argb(230, 255, 255, 255) else Color.argb(82, 255, 255, 255),
            if (isLightBg) Color.argb(90, 255, 255, 255) else Color.argb(22, 255, 255, 255),
            Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(pillRect, cornerRadius, cornerRadius, pillStrokePaint)
        pillStrokePaint.shader = null
    }

    private fun drawHeroBentoTile(
        canvas: Canvas,
        left: Float,
        top: Float,
        width: Float,
        height: Float,
        density: Float,
        status: CountdownStatus,
        isLightBg: Boolean
    ) {
        val accent = status.event.colorArgb.toInt()
        val companion = CountdownPresets.companionGradientColor(status.event.colorArgb).toInt()
        val primaryInk = if (isLightBg) Color.rgb(15, 23, 42) else Color.WHITE
        val secondaryInk = if (isLightBg) Color.argb(150, 15, 23, 42) else Color.argb(165, 255, 255, 255)
        val trackInk = if (isLightBg) Color.argb(28, 15, 23, 42) else Color.argb(36, 255, 255, 255)

        drawGlassBentoSurface(
            canvas = canvas,
            left = left,
            top = top,
            width = width,
            height = height,
            cornerRadius = 20f * density,
            accentColor = accent,
            density = density,
            isLightBg = isLightBg
        )

        val padH = 16f * density
        val contentLeft = left + padH
        val contentRight = left + width - padH

        // Glowing accent dot + Title
        fillPaint.color = accent
        canvas.drawCircle(contentLeft + 4f * density, top + 24f * density, 4f * density, fillPaint)

        textPaint.textAlign = Paint.Align.LEFT
        textPaint.typeface = mediumTypeface
        textPaint.textSize = 15f * density
        textPaint.color = primaryInk
        canvas.drawText(ellipsize(status.event.title, 16), contentLeft + 14f * density, top + 29f * density, textPaint)

        // Date + Percentage
        subTextPaint.textAlign = Paint.Align.LEFT
        subTextPaint.typeface = regularTypeface
        subTextPaint.textSize = 11f * density
        subTextPaint.color = secondaryInk
        val pct = (status.remainingFraction * 100).toInt()
        canvas.drawText(
            "${status.effectiveTargetDate.format(dateFormatter)} · $pct%",
            contentLeft + 14f * density,
            top + 46f * density,
            subTextPaint
        )

        // Large sculpted day count on the right
        textPaint.textAlign = Paint.Align.RIGHT
        textPaint.typeface = lightTypeface
        textPaint.textSize = 38f * density
        textPaint.color = primaryInk
        val daysStr = if (status.isCompleted) "0" else status.remainingDays.toString()
        canvas.drawText(daysStr, contentRight, top + 42f * density, textPaint)

        subTextPaint.textAlign = Paint.Align.RIGHT
        subTextPaint.typeface = mediumTypeface
        subTextPaint.letterSpacing = 0.12f
        subTextPaint.textSize = 9f * density
        subTextPaint.color = accent
        canvas.drawText(
            if (status.isCompleted) "HÔM NAY" else "NGÀY",
            contentRight,
            top + 55f * density,
            subTextPaint
        )
        subTextPaint.letterSpacing = 0f

        // Crisp gradient progress bar near bottom of tile
        val barY = top + height - 16f * density
        val barH = 3.5f * density
        barRect.set(contentLeft, barY, contentRight, barY + barH)
        fillPaint.color = trackInk
        canvas.drawRoundRect(barRect, barH / 2f, barH / 2f, fillPaint)

        if (status.remainingFraction > 0.01f) {
            val activeW = (contentRight - contentLeft) * status.remainingFraction
            barRect.set(contentLeft, barY, contentLeft + activeW, barY + barH)
            fillPaint.color = Color.WHITE
            fillPaint.shader = LinearGradient(
                contentLeft, barY, contentLeft + activeW, barY,
                companion, accent, Shader.TileMode.CLAMP
            )
            canvas.drawRoundRect(barRect, barH / 2f, barH / 2f, fillPaint)
            fillPaint.shader = null
        }
    }

    private fun drawMiniBentoTile(
        canvas: Canvas,
        left: Float,
        top: Float,
        width: Float,
        height: Float,
        density: Float,
        status: CountdownStatus,
        isLightBg: Boolean
    ) {
        val accent = status.event.colorArgb.toInt()
        val companion = CountdownPresets.companionGradientColor(status.event.colorArgb).toInt()
        val primaryInk = if (isLightBg) Color.rgb(15, 23, 42) else Color.WHITE
        val secondaryInk = if (isLightBg) Color.argb(145, 15, 23, 42) else Color.argb(165, 255, 255, 255)
        val trackInk = if (isLightBg) Color.argb(26, 15, 23, 42) else Color.argb(34, 255, 255, 255)

        drawGlassBentoSurface(
            canvas = canvas,
            left = left,
            top = top,
            width = width,
            height = height,
            cornerRadius = 17f * density,
            accentColor = accent,
            density = density,
            isLightBg = isLightBg
        )

        val padH = 12f * density
        val contentLeft = left + padH
        val contentRight = left + width - padH

        // Top row: Sculpted number + small "ngày" on left, mini circular progress ring on right
        textPaint.textAlign = Paint.Align.LEFT
        textPaint.typeface = lightTypeface
        textPaint.textSize = 24f * density
        textPaint.color = primaryInk
        val daysStr = if (status.isCompleted) "0" else status.remainingDays.toString()
        canvas.drawText(daysStr, contentLeft, top + 31f * density, textPaint)

        val numW = textPaint.measureText(daysStr)
        subTextPaint.textAlign = Paint.Align.LEFT
        subTextPaint.typeface = mediumTypeface
        subTextPaint.textSize = 9.5f * density
        subTextPaint.color = accent
        canvas.drawText(
            if (status.isCompleted) "hôm nay" else "ngày",
            contentLeft + numW + 4f * density,
            top + 30f * density,
            subTextPaint
        )

        // Mini circular progress ring (Apple Watch style) on top-right
        val ringR = 9f * density
        val ringCx = contentRight - ringR
        val ringCy = top + 22f * density
        trackPaint.strokeWidth = 2.4f * density
        trackPaint.color = trackInk
        canvas.drawCircle(ringCx, ringCy, ringR, trackPaint)

        if (status.remainingFraction > 0.01f) {
            arcRect.set(ringCx - ringR, ringCy - ringR, ringCx + ringR, ringCy + ringR)
            activePaint.strokeWidth = 2.4f * density
            activePaint.shader = LinearGradient(
                arcRect.left, arcRect.top, arcRect.right, arcRect.bottom,
                companion, accent, Shader.TileMode.CLAMP
            )
            canvas.drawArc(arcRect, -90f, 360f * status.remainingFraction, false, activePaint)
            activePaint.shader = null
        }

        // Bottom: Event title
        val maxChars = if (width > 180f * density) 22 else 13
        textPaint.textAlign = Paint.Align.LEFT
        textPaint.typeface = mediumTypeface
        textPaint.textSize = 11.5f * density
        textPaint.color = withAlpha(primaryInk, 230)
        canvas.drawText(ellipsize(status.event.title, maxChars), contentLeft, top + height - 22f * density, textPaint)

        // Subtle date below title
        subTextPaint.textAlign = Paint.Align.LEFT
        subTextPaint.typeface = regularTypeface
        subTextPaint.textSize = 9.5f * density
        subTextPaint.color = secondaryInk
        canvas.drawText(
            status.effectiveTargetDate.format(dateFormatter),
            contentLeft,
            top + height - 9f * density,
            subTextPaint
        )
    }

    private fun ellipsize(text: String, maxChars: Int): String {
        return if (text.length <= maxChars) text else text.take(maxChars - 1) + "…"
    }

    private fun drawRefinedGlowPath(
        canvas: Canvas,
        path: Path,
        color: Int,
        baseStrokePx: Float,
        tightFlush: Boolean = false
    ) {
        if (tightFlush) {
            glowPaint.strokeWidth = baseStrokePx * 1.45f
            glowPaint.color = withAlpha(color, 26)
            canvas.drawPath(path, glowPaint)
            return
        }
        glowPaint.strokeWidth = baseStrokePx * 2.0f
        glowPaint.color = withAlpha(color, 16)
        canvas.drawPath(path, glowPaint)

        glowPaint.strokeWidth = baseStrokePx * 1.4f
        glowPaint.color = withAlpha(color, 36)
        canvas.drawPath(path, glowPaint)
    }

    private fun drawRefinedGlowLine(
        canvas: Canvas,
        x1: Float, y1: Float, x2: Float, y2: Float,
        color: Int,
        baseStrokePx: Float
    ) {
        glowPaint.strokeWidth = baseStrokePx * 2.0f
        glowPaint.color = withAlpha(color, 16)
        canvas.drawLine(x1, y1, x2, y2, glowPaint)

        glowPaint.strokeWidth = baseStrokePx * 1.4f
        glowPaint.color = withAlpha(color, 36)
        canvas.drawLine(x1, y1, x2, y2, glowPaint)
    }

    private fun drawCometTip(
        canvas: Canvas,
        x: Float,
        y: Float,
        accentColor: Int,
        strokePx: Float,
        glowEnabled: Boolean,
        isLightBg: Boolean
    ) {
        if (glowEnabled) {
            val haloRadius = strokePx * 2.3f
            fillPaint.shader = RadialGradient(
                x, y, haloRadius,
                intArrayOf(
                    withAlpha(Color.WHITE, 175),
                    withAlpha(accentColor, 110),
                    Color.TRANSPARENT
                ),
                floatArrayOf(0f, 0.42f, 1f),
                Shader.TileMode.CLAMP
            )
            canvas.drawCircle(x, y, haloRadius, fillPaint)
            fillPaint.shader = null
        }

        fillPaint.color = if (isLightBg) accentColor else Color.WHITE
        canvas.drawCircle(x, y, strokePx * 0.48f, fillPaint)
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
        insetPadding: Float,
        isLightBg: Boolean
    ) {
        subTextPaint.textAlign = Paint.Align.CENTER
        subTextPaint.typeface = mediumTypeface
        subTextPaint.textSize = 10f * density
        subTextPaint.color = if (isLightBg) Color.rgb(15, 23, 42) else Color.WHITE

        val textW = subTextPaint.measureText(text)
        val padH = 8f * density
        val padV = 4f * density
        val pillW = textW + padH * 2f
        val pillH = 13f * density + padV * 2f

        val safeMargin = max(insetPadding, 8f * density)
        val cx = anchorX.coerceIn(
            safeMargin + pillW / 2f,
            max(safeMargin + pillW / 2f, boundsW - safeMargin - pillW / 2f)
        )
        val cy = anchorY.coerceIn(
            safeMargin + pillH / 2f,
            max(safeMargin + pillH / 2f, boundsH - safeMargin - pillH / 2f)
        )

        pillRect.set(cx - pillW / 2f, cy - pillH / 2f, cx + pillW / 2f, cy + pillH / 2f)
        pillBgPaint.color = if (isLightBg) Color.argb(220, 255, 255, 255) else Color.argb(185, 8, 12, 22)
        canvas.drawRoundRect(pillRect, pillH / 2f, pillH / 2f, pillBgPaint)

        pillStrokePaint.strokeWidth = 0.8f * density
        pillStrokePaint.color = withAlpha(accentColor, 175)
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
