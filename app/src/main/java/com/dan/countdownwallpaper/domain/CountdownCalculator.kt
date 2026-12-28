package com.dan.countdownwallpaper.domain

import com.dan.countdownwallpaper.model.CountdownEvent
import com.dan.countdownwallpaper.model.DrainMode
import java.time.LocalDate
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit

data class CountdownStatus(
    val event: CountdownEvent,
    val effectiveStartDate: LocalDate,
    val effectiveTargetDate: LocalDate,
    val remainingDays: Long,
    val totalDays: Long,
    val remainingFraction: Float,
    val isCompleted: Boolean
)

data class CountdownDetailedRemaining(
    val status: CountdownStatus,
    val days: Long,
    val hours: Long,
    val minutes: Long,
    val seconds: Long,
    val totalRemainingSeconds: Long,
    val elapsedDays: Long,
    val elapsedHours: Long,
    val exactFraction: Float
)

object CountdownCalculator {

    fun computeDetailed(
        event: CountdownEvent,
        now: ZonedDateTime
    ): CountdownDetailedRemaining {
        val status = compute(event, now, DrainMode.CONTINUOUS)
        val startInstant = status.effectiveStartDate.atStartOfDay(now.zone).toInstant().epochSecond
        val targetInstant = status.effectiveTargetDate.atStartOfDay(now.zone).toInstant().epochSecond
        val nowInstant = now.toInstant().epochSecond

        val totalSec = (targetInstant - startInstant).coerceAtLeast(1L)
        val remSec = (targetInstant - nowInstant).coerceAtLeast(0L)
        val elapsedSec = (nowInstant - startInstant).coerceAtLeast(0L)

        val days = remSec / 86_400L
        val hours = (remSec % 86_400L) / 3_600L
        val minutes = (remSec % 3_600L) / 60L
        val seconds = remSec % 60L

        val elapsedDays = elapsedSec / 86_400L
        val elapsedHours = (elapsedSec % 86_400L) / 3_600L
        val exactFraction = (remSec.toDouble() / totalSec.toDouble()).toFloat().coerceIn(0f, 1f)

        return CountdownDetailedRemaining(
            status = status,
            days = days,
            hours = hours,
            minutes = minutes,
            seconds = seconds,
            totalRemainingSeconds = remSec,
            elapsedDays = elapsedDays,
            elapsedHours = elapsedHours,
            exactFraction = exactFraction
        )
    }

    fun compute(
        event: CountdownEvent,
        now: ZonedDateTime,
        drainMode: DrainMode
    ): CountdownStatus {
        val today = now.toLocalDate()
        val origStart = LocalDate.ofEpochDay(event.startDateEpochDay)
        val origTarget = LocalDate.ofEpochDay(event.targetDateEpochDay)

        val (effectiveStart, effectiveTarget) = resolveEffectiveDates(
            origStart = origStart,
            origTarget = origTarget,
            today = today,
            repeatYearly = event.repeatYearly
        )

        val totalDays = ChronoUnit.DAYS.between(effectiveStart, effectiveTarget).coerceAtLeast(1L)
        val rawRemainingDays = ChronoUnit.DAYS.between(today, effectiveTarget)
        val remainingDays = rawRemainingDays.coerceAtLeast(0L)
        val isCompleted = rawRemainingDays <= 0L

        val fraction = when {
            isCompleted -> 0f
            drainMode == DrainMode.DAILY_STEP -> {
                (remainingDays.toFloat() / totalDays.toFloat()).coerceIn(0f, 1f)
            }
            else -> {
                val startSec = effectiveStart.atStartOfDay(now.zone).toInstant().epochSecond
                val targetSec = effectiveTarget.atStartOfDay(now.zone).toInstant().epochSecond
                val nowSec = now.toInstant().epochSecond
                val totalSec = (targetSec - startSec).coerceAtLeast(1L)
                val remSec = (targetSec - nowSec).coerceAtLeast(0L)
                (remSec.toDouble() / totalSec.toDouble()).toFloat().coerceIn(0f, 1f)
            }
        }

        return CountdownStatus(
            event = event,
            effectiveStartDate = effectiveStart,
            effectiveTargetDate = effectiveTarget,
            remainingDays = remainingDays,
            totalDays = totalDays,
            remainingFraction = fraction,
            isCompleted = isCompleted
        )
    }

    private fun resolveEffectiveDates(
        origStart: LocalDate,
        origTarget: LocalDate,
        today: LocalDate,
        repeatYearly: Boolean
    ): Pair<LocalDate, LocalDate> {
        if (!repeatYearly || !today.isAfter(origTarget)) {
            val safeStart = if (origStart.isAfter(origTarget)) origTarget else origStart
            return safeStart to origTarget
        }

        var nextTarget = origTarget.withYear(today.year)
        if (today.isAfter(nextTarget)) {
            nextTarget = origTarget.withYear(today.year + 1)
        }

        val originalSpan = ChronoUnit.DAYS.between(origStart, origTarget)
            .coerceIn(1L, 366L)
        val nextStart = nextTarget.minusDays(originalSpan)
        return nextStart to nextTarget
    }
}
