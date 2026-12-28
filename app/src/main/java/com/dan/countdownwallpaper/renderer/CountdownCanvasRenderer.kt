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
        val effectiveDensity = density * scaleFactor
        val config = state.config

        val enabledStatuses = state.events
            .filter { it.isEnabled }
            .sortedBy { it.sortOrder }
            .map { CountdownCalculator.compute(it, now, config.drainMode) }

        val isLightBg = config.backgroundType != BackgroundType.IMAGE &&
            isColorLight(config.backgroundColorArgb.toInt())

        drawBackground(canvas, width, height, config, enabledStatuses, isLightBg)

        if (enabledStatuses.isNotEmpty()) {
            when (config.layoutMode) {
                BorderLayoutMode.CONCENTRIC -> drawConcentricBorders(
                    canvas = canvas,
                    width = width,
                    height = height,
                    density = effectiveDensity,
                    config = config,
                    statuses = enabledStatuses,
                    isLightBg = isLightBg
                )
                BorderLayoutMode.PER_EDGE -> drawPerEdgeBorders(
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
                bgPaint.shader = LinearGradient(
                    0f, 0f, width * 0.35f, height,
                    config.backgroundColorArgb.toInt(),
                    config.gradientEndColorArgb.toInt(),
                    Shader.TileMode.CLAMP
                )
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
                    drawRefinedGlowPath(canvas, activePath, eventColor, strokePx)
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
        val outerMarginPx = 5f * density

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
            }
            CenterTextMode.ACTIVE_LIST -> {
                val visibleList = statuses.take(5)
                val blockWidth = min(width * 0.72f, 300f * density)
                val left = centerX - blockWidth / 2f
                val right = centerX + blockWidth / 2f

                // Measure total height: Hero first item + compact secondary items
                val heroHeight = 76f * density
                val secondaryRowHeight = 46f * density
                val secondaryCount = max(0, visibleList.size - 1)
                val totalHeight = heroHeight + secondaryCount * secondaryRowHeight
                val startY = centerY - totalHeight / 2f

                // 1) Hero top event (floating, borderless editorial typography)
                val hero = visibleList.first()
                val heroAccent = hero.event.colorArgb.toInt()
                val heroCompanion = CountdownPresets.companionGradientColor(hero.event.colorArgb).toInt()

                // Slim rounded vertical accent bar on the left
                val barW = 3.2f * density
                val heroBarTop = startY + 8f * density
                val heroBarBottom = startY + 52f * density
                barRect.set(left, heroBarTop, left + barW, heroBarBottom)
                fillPaint.shader = LinearGradient(
                    left, heroBarTop, left, heroBarBottom,
                    heroCompanion, heroAccent, Shader.TileMode.CLAMP
                )
                canvas.drawRoundRect(barRect, barW / 2f, barW / 2f, fillPaint)
                fillPaint.shader = null

                // Title & date on the left
                val textLeft = left + 14f * density
                textPaint.textAlign = Paint.Align.LEFT
                textPaint.typeface = mediumTypeface
                textPaint.textSize = 16.5f * density
                textPaint.color = primaryInk
                canvas.drawText(hero.event.title.take(18), textLeft, startY + 26f * density, textPaint)

                subTextPaint.textAlign = Paint.Align.LEFT
                subTextPaint.typeface = regularTypeface
                subTextPaint.textSize = 11.5f * density
                subTextPaint.color = secondaryInk
                val heroPct = (hero.remainingFraction * 100).toInt()
                canvas.drawText(
                    "${hero.effectiveTargetDate.format(dateFormatter)}  ·  $heroPct%",
                    textLeft,
                    startY + 45f * density,
                    subTextPaint
                )

                // Large sculpted tabular day count on the right
                textPaint.textAlign = Paint.Align.RIGHT
                textPaint.typeface = lightTypeface
                textPaint.textSize = 42f * density
                textPaint.color = primaryInk
                val heroDaysText = if (hero.isCompleted) "0" else hero.remainingDays.toString()
                canvas.drawText(heroDaysText, right, startY + 41f * density, textPaint)

                subTextPaint.textAlign = Paint.Align.RIGHT
                subTextPaint.typeface = mediumTypeface
                subTextPaint.letterSpacing = 0.12f
                subTextPaint.textSize = 9.5f * density
                subTextPaint.color = heroAccent
                canvas.drawText(
                    if (hero.isCompleted) "HÔM NAY" else "NGÀY",
                    right,
                    startY + 55f * density,
                    subTextPaint
                )
                subTextPaint.letterSpacing = 0f

                // Razor-thin inline progress hairline under hero
                val lineY = startY + heroHeight - 10f * density
                dividerPaint.strokeWidth = 1.5f * density
                dividerPaint.color = subtleDivider
                canvas.drawLine(left, lineY, right, lineY, dividerPaint)

                if (hero.remainingFraction > 0.01f) {
                    val activeEnd = left + (right - left) * hero.remainingFraction
                    dividerPaint.color = Color.WHITE
                    dividerPaint.strokeWidth = 2f * density
                    dividerPaint.shader = LinearGradient(
                        left, lineY, activeEnd, lineY,
                        heroCompanion, heroAccent, Shader.TileMode.CLAMP
                    )
                    canvas.drawLine(left, lineY, activeEnd, lineY, dividerPaint)
                    dividerPaint.shader = null
                }

                // 2) Secondary events (clean airy rows)
                for (i in 1 until visibleList.size) {
                    val status = visibleList[i]
                    val rowTop = startY + heroHeight + (i - 1) * secondaryRowHeight
                    val rowCenterY = rowTop + secondaryRowHeight / 2f
                    val accent = status.event.colorArgb.toInt()
                    val companion = CountdownPresets.companionGradientColor(status.event.colorArgb).toInt()

                    // Slim vertical color pill
                    val secBarH = 22f * density
                    barRect.set(left, rowCenterY - secBarH / 2f, left + barW, rowCenterY + secBarH / 2f)
                    fillPaint.shader = LinearGradient(
                        left, barRect.top, left, barRect.bottom,
                        companion, accent, Shader.TileMode.CLAMP
                    )
                    canvas.drawRoundRect(barRect, barW / 2f, barW / 2f, fillPaint)
                    fillPaint.shader = null

                    // Title
                    textPaint.textAlign = Paint.Align.LEFT
                    textPaint.typeface = mediumTypeface
                    textPaint.textSize = 13.5f * density
                    textPaint.color = withAlpha(primaryInk, 235)
                    canvas.drawText(status.event.title.take(18), textLeft, rowCenterY - 1f * density, textPaint)

                    // Date + %
                    subTextPaint.textAlign = Paint.Align.LEFT
                    subTextPaint.typeface = regularTypeface
                    subTextPaint.textSize = 10.5f * density
                    subTextPaint.color = secondaryInk
                    val pct = (status.remainingFraction * 100).toInt()
                    canvas.drawText(
                        "${status.effectiveTargetDate.format(dateFormatter)}  ·  $pct%",
                        textLeft,
                        rowCenterY + 13f * density,
                        subTextPaint
                    )

                    // Days count right-aligned
                    textPaint.textAlign = Paint.Align.RIGHT
                    textPaint.typeface = lightTypeface
                    textPaint.textSize = 20f * density
                    textPaint.color = accent
                    val daysStr = if (status.isCompleted) "0d" else "${status.remainingDays}d"
                    canvas.drawText(daysStr, right, rowCenterY + 6f * density, textPaint)

                    // Hairline divider between secondary rows
                    if (i < visibleList.lastIndex) {
                        val divY = rowTop + secondaryRowHeight - 1f * density
                        dividerPaint.strokeWidth = 0.7f * density
                        dividerPaint.color = subtleDivider
                        canvas.drawLine(textLeft, divY, right, divY, dividerPaint)
                    }
                }
            }
        }
    }

    private fun drawRefinedGlowPath(canvas: Canvas, path: Path, color: Int, baseStrokePx: Float) {
        glowPaint.strokeWidth = baseStrokePx * 2.5f
        glowPaint.color = withAlpha(color, 18)
        canvas.drawPath(path, glowPaint)

        glowPaint.strokeWidth = baseStrokePx * 1.55f
        glowPaint.color = withAlpha(color, 44)
        canvas.drawPath(path, glowPaint)
    }

    private fun drawRefinedGlowLine(
        canvas: Canvas,
        x1: Float, y1: Float, x2: Float, y2: Float,
        color: Int,
        baseStrokePx: Float
    ) {
        glowPaint.strokeWidth = baseStrokePx * 2.5f
        glowPaint.color = withAlpha(color, 18)
        canvas.drawLine(x1, y1, x2, y2, glowPaint)

        glowPaint.strokeWidth = baseStrokePx * 1.55f
        glowPaint.color = withAlpha(color, 44)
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
