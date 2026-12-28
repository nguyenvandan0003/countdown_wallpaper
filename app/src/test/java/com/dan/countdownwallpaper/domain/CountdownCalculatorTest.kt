package com.dan.countdownwallpaper.domain

import com.dan.countdownwallpaper.model.CountdownEvent
import com.dan.countdownwallpaper.model.DrainMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

class CountdownCalculatorTest {

    private val zone = ZoneId.of("Asia/Ho_Chi_Minh")

    @Test
    fun dailyStep_shrinksByOneFiftiethEachDay() {
        val start = LocalDate.of(2026, 12, 18)
        val target = start.plusDays(50)
        val event = CountdownEvent(
            title = "Tết",
            startDateEpochDay = start.toEpochDay(),
            targetDateEpochDay = target.toEpochDay()
        )

        val day0 = CountdownCalculator.compute(
            event = event,
            now = start.atTime(10, 0).atZone(zone),
            drainMode = DrainMode.DAILY_STEP
        )
        assertEquals(50L, day0.remainingDays)
        assertEquals(50L, day0.totalDays)
        assertEquals(1.0f, day0.remainingFraction, 0.0001f)
        assertFalse(day0.isCompleted)

        val day1 = CountdownCalculator.compute(
            event = event,
            now = start.plusDays(1).atTime(10, 0).atZone(zone),
            drainMode = DrainMode.DAILY_STEP
        )
        assertEquals(49L, day1.remainingDays)
        assertEquals(49f / 50f, day1.remainingFraction, 0.0001f)

        val day25 = CountdownCalculator.compute(
            event = event,
            now = start.plusDays(25).atTime(10, 0).atZone(zone),
            drainMode = DrainMode.DAILY_STEP
        )
        assertEquals(25L, day25.remainingDays)
        assertEquals(0.5f, day25.remainingFraction, 0.0001f)

        val dayTarget = CountdownCalculator.compute(
            event = event,
            now = target.atTime(9, 0).atZone(zone),
            drainMode = DrainMode.DAILY_STEP
        )
        assertEquals(0L, dayTarget.remainingDays)
        assertEquals(0.0f, dayTarget.remainingFraction, 0.0001f)
        assertTrue(dayTarget.isCompleted)
    }

    @Test
    fun continuousMode_reflectsTimeOfDaySmoothly() {
        val start = LocalDate.of(2027, 1, 1)
        val target = LocalDate.of(2027, 1, 11) // 10 days
        val event = CountdownEvent(
            title = "Test",
            startDateEpochDay = start.toEpochDay(),
            targetDateEpochDay = target.toEpochDay()
        )

        // Halfway through day 1 (12:00 on Jan 1) -> 9.5 days remaining out of 10 = 0.95
        val status = CountdownCalculator.compute(
            event = event,
            now = ZonedDateTime.of(2027, 1, 1, 12, 0, 0, 0, zone),
            drainMode = DrainMode.CONTINUOUS
        )
        assertEquals(0.95f, status.remainingFraction, 0.001f)
    }

    @Test
    fun repeatYearly_rollsOverToNextYearAfterTargetPasses() {
        val start = LocalDate.of(2026, 12, 1)
        val target = LocalDate.of(2026, 12, 31) // 30-day span
        val event = CountdownEvent(
            title = "Sinh nhật",
            startDateEpochDay = start.toEpochDay(),
            targetDateEpochDay = target.toEpochDay(),
            repeatYearly = true
        )

        val nextYearNow = LocalDate.of(2027, 12, 16).atTime(8, 0).atZone(zone)
        val status = CountdownCalculator.compute(
            event = event,
            now = nextYearNow,
            drainMode = DrainMode.DAILY_STEP
        )
        assertEquals(LocalDate.of(2027, 12, 31), status.effectiveTargetDate)
        assertEquals(15L, status.remainingDays)
        assertEquals(30L, status.totalDays)
        assertEquals(0.5f, status.remainingFraction, 0.001f)
        assertFalse(status.isCompleted)
    }

    @Test
    fun pastEventWithoutRepeat_returnsCompletedZeroFraction() {
        val start = LocalDate.of(2025, 1, 1)
        val target = LocalDate.of(2025, 2, 1)
        val event = CountdownEvent(
            title = "Past",
            startDateEpochDay = start.toEpochDay(),
            targetDateEpochDay = target.toEpochDay(),
            repeatYearly = false
        )

        val status = CountdownCalculator.compute(
            event = event,
            now = LocalDate.of(2026, 12, 25).atTime(10, 0).atZone(zone),
            drainMode = DrainMode.DAILY_STEP
        )
        assertTrue(status.isCompleted)
        assertEquals(0L, status.remainingDays)
        assertEquals(0f, status.remainingFraction, 0.0001f)
    }

    @Test
    fun computeDetailed_breaksDownDaysHoursMinutesSeconds() {
        val start = LocalDate.of(2027, 1, 1)
        val target = LocalDate.of(2027, 1, 11)
        val event = CountdownEvent(
            title = "Chi tiết",
            startDateEpochDay = start.toEpochDay(),
            targetDateEpochDay = target.toEpochDay()
        )

        // 2027-01-08 10:15:30 -> remaining to 2027-01-11 00:00:00 is 2d 13h 44m 30s
        val now = ZonedDateTime.of(2027, 1, 8, 10, 15, 30, 0, zone)
        val detail = CountdownCalculator.computeDetailed(event, now)

        assertEquals(2L, detail.days)
        assertEquals(13L, detail.hours)
        assertEquals(44L, detail.minutes)
        assertEquals(30L, detail.seconds)
        assertEquals(7L, detail.elapsedDays)
        assertEquals(10L, detail.elapsedHours)
    }
}
