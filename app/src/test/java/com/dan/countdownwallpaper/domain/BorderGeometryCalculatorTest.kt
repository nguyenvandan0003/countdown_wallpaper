package com.dan.countdownwallpaper.domain

import com.dan.countdownwallpaper.model.EdgePosition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BorderGeometryCalculatorTest {

    @Test
    fun concentricLayers_stepInwardWithoutOverlap() {
        val layer0 = BorderGeometryCalculator.computeConcentricLayer(
            width = 1080f,
            height = 2400f,
            layerIndex = 0,
            strokeWidthPx = 18f,
            gapPx = 12f,
            baseCornerRadiusPx = 96f
        )
        val layer1 = BorderGeometryCalculator.computeConcentricLayer(
            width = 1080f,
            height = 2400f,
            layerIndex = 1,
            strokeWidthPx = 18f,
            gapPx = 12f,
            baseCornerRadiusPx = 96f
        )

        assertTrue(layer0.isValid)
        assertTrue(layer1.isValid)
        // Layer 0 inset = 9, Layer 1 inset = 9 + 30 = 39
        assertEquals(9f, layer0.left, 0.01f)
        assertEquals(39f, layer1.left, 0.01f)
        assertEquals(layer0.left + 30f, layer1.left, 0.01f)
        assertEquals(layer0.right - 30f, layer1.right, 0.01f)
        // Corner radius shrinks smoothly inward and never goes negative
        assertTrue(layer1.cornerRadiusPx < layer0.cornerRadiusPx)
        assertTrue(layer1.cornerRadiusPx >= 0f)
    }

    @Test
    fun perEdgeSegments_scaleLengthByFractionAndStackInward() {
        val topFull = BorderGeometryCalculator.computeEdgeSegment(
            width = 1000f,
            height = 2000f,
            edge = EdgePosition.TOP,
            layerIndex = 0,
            strokeWidthPx = 10f,
            gapPx = 8f,
            cornerPaddingPx = 50f,
            fraction = 1.0f
        )
        val topHalf = BorderGeometryCalculator.computeEdgeSegment(
            width = 1000f,
            height = 2000f,
            edge = EdgePosition.TOP,
            layerIndex = 1,
            strokeWidthPx = 10f,
            gapPx = 8f,
            cornerPaddingPx = 50f,
            fraction = 0.5f
        )

        // Full segment covers 50..950 -> length 900
        assertEquals(50f, topFull.activeStartX, 0.01f)
        assertEquals(950f, topFull.activeEndX, 0.01f)

        // Half segment covers 50..500 -> length 450, shifted down by stroke+gap (18px)
        assertEquals(50f, topHalf.activeStartX, 0.01f)
        assertEquals(500f, topHalf.activeEndX, 0.01f)
        assertEquals(topFull.activeStartY + 18f, topHalf.activeStartY, 0.01f)
    }
}
