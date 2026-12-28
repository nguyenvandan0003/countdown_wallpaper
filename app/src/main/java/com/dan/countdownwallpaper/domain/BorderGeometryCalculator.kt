package com.dan.countdownwallpaper.domain

import com.dan.countdownwallpaper.model.EdgePosition
import kotlin.math.max
import kotlin.math.min

data class ConcentricLayerGeometry(
    val layerIndex: Int,
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
    val cornerRadiusPx: Float
) {
    val isValid: Boolean
        get() = right > left && bottom > top
}

data class EdgeSegmentGeometry(
    val edge: EdgePosition,
    val layerIndex: Int,
    val trackStartX: Float,
    val trackStartY: Float,
    val trackEndX: Float,
    val trackEndY: Float,
    val activeStartX: Float,
    val activeStartY: Float,
    val activeEndX: Float,
    val activeEndY: Float
)

object BorderGeometryCalculator {

    fun computeConcentricLayer(
        width: Float,
        height: Float,
        layerIndex: Int,
        strokeWidthPx: Float,
        gapPx: Float,
        baseCornerRadiusPx: Float,
        outerMarginPx: Float = 0f
    ): ConcentricLayerGeometry {
        val firstInset = outerMarginPx + (strokeWidthPx / 2f)
        val stepOffset = layerIndex * (strokeWidthPx + gapPx)
        val inset = firstInset + stepOffset
        val left = inset
        val top = inset
        val right = width - inset
        val bottom = height - inset
        val maxAllowedRadius = max(0f, min(right - left, bottom - top) / 2f)
        val minSmoothRadius = min(baseCornerRadiusPx * 0.35f, strokeWidthPx * 2f)
        val rawRadius = if (baseCornerRadiusPx <= 0f) {
            0f
        } else {
            // True concentric radius subtraction (R - stepOffset) keeps flush (0dp gap) borders tightly nested at corners
            max(minSmoothRadius, baseCornerRadiusPx - stepOffset)
        }
        val radius = rawRadius.coerceAtMost(maxAllowedRadius)
        return ConcentricLayerGeometry(
            layerIndex = layerIndex,
            left = left,
            top = top,
            right = right,
            bottom = bottom,
            cornerRadiusPx = radius
        )
    }

    fun computeEdgeSegment(
        width: Float,
        height: Float,
        edge: EdgePosition,
        layerIndex: Int,
        strokeWidthPx: Float,
        gapPx: Float,
        cornerPaddingPx: Float,
        fraction: Float,
        outerMarginPx: Float = 0f
    ): EdgeSegmentGeometry {
        val clampedFraction = fraction.coerceIn(0f, 1f)
        val inset = outerMarginPx + (strokeWidthPx / 2f) + layerIndex * (strokeWidthPx + gapPx)
        val pad = max(cornerPaddingPx, inset + strokeWidthPx)

        val (tsX, tsY, teX, teY) = when (edge) {
            EdgePosition.TOP -> Quad(pad, inset, max(pad, width - pad), inset)
            EdgePosition.RIGHT -> Quad(width - inset, pad, width - inset, max(pad, height - pad))
            EdgePosition.BOTTOM -> Quad(max(pad, width - pad), height - inset, pad, height - inset)
            EdgePosition.LEFT -> Quad(inset, max(pad, height - pad), inset, pad)
        }

        val activeEndX = tsX + (teX - tsX) * clampedFraction
        val activeEndY = tsY + (teY - tsY) * clampedFraction

        return EdgeSegmentGeometry(
            edge = edge,
            layerIndex = layerIndex,
            trackStartX = tsX,
            trackStartY = tsY,
            trackEndX = teX,
            trackEndY = teY,
            activeStartX = tsX,
            activeStartY = tsY,
            activeEndX = activeEndX,
            activeEndY = activeEndY
        )
    }

    private data class Quad(val a: Float, val b: Float, val c: Float, val d: Float)
}
