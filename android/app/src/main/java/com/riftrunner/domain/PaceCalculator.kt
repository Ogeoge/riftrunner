package com.riftrunner.domain

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters
import java.time.temporal.WeekFields
import java.util.Locale

/**
 * Derived UI model for the Home dashboard for the current locale week.
 */
data class WeeklyStats(
    /** Start of week based on device locale week definition. */
    val weekStartLocalDate: LocalDate,
    /** Exclusive end boundary (start + 7 days) in local date. */
    val weekEndExclusiveLocalDate: LocalDate,
    /** Sum of distanceKm for runs in the current week. */
    val weeklyTotalDistanceKm: Double,
    /**
     * Average pace for runs in the week computed as totalDurationSeconds / totalDistanceKm.
     * Is 0.0 when no runs; UI should display a placeholder.
     */
    val weeklyAveragePaceSecondsPerKm: Double
)

object PaceCalculator {

    /**
     * Calculates the pace in seconds per kilometer.
     *
     * @param distanceKm The distance in kilometers. Must be > 0.
     * @param durationSeconds The duration in seconds.
     * @return The pace in seconds per kilometer, or 0.0 if distance is not positive.
     */
    fun calculatePaceSecondsPerKm(distanceKm: Double, durationSeconds: Long): Double {
        if (distanceKm <= 0) {
            return 0.0
        }
        return durationSeconds / distanceKm
    }

    /**
     * Calculates weekly running statistics based on a list of runs, for the current week
     * as defined by the device's locale.
     *
     * @param runs The list of all runs to consider.
     * @param now The current moment, used to determine the current week.
     * @param zoneId The device's current time zone.
     * @param locale The device's current locale, used to determine the first day of the week.
     * @return A [WeeklyStats] object containing the calculated statistics for the current week.
     */
    fun calculateWeeklyStats(
        runs: List<Run>,
        now: Instant,
        zoneId: ZoneId,
        locale: Locale = Locale.getDefault()
    ): WeeklyStats {
        val today = now.atZone(zoneId).toLocalDate()
        val weekFields = WeekFields.of(locale)
        val firstDayOfWeek = weekFields.firstDayOfWeek

        val weekStart = today.with(TemporalAdjusters.previousOrSame(firstDayOfWeek))
        val weekEndExclusive = weekStart.plusDays(7)

        val runsThisWeek = runs.filter { run ->
            val runDate = run.dateTime.atZone(zoneId).toLocalDate()
            !runDate.isBefore(weekStart) && runDate.isBefore(weekEndExclusive)
        }

        val totalDistanceKm = runsThisWeek.sumOf { it.distanceKm }
        val totalDurationSeconds = runsThisWeek.sumOf { it.durationSeconds }

        val averagePace = if (totalDistanceKm > 0) {
            totalDurationSeconds / totalDistanceKm
        } else {
            0.0
        }

        return WeeklyStats(
            weekStartLocalDate = weekStart,
            weekEndExclusiveLocalDate = weekEndExclusive,
            weeklyTotalDistanceKm = totalDistanceKm,
            weeklyAveragePaceSecondsPerKm = averagePace
        )
    }
}
