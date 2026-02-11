package com.riftrunner.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale

class PaceCalculatorTest {

    private val delta = 0.001

    @Test
    fun `calculatePaceSecondsPerKm with valid inputs returns correct pace`() {
        // 5 km in 25 minutes (1500 seconds)
        val pace = PaceCalculator.calculatePaceSecondsPerKm(distanceKm = 5.0, durationSeconds = 1500L)
        assertEquals(300.0, pace, delta)
    }

    @Test
    fun `calculatePaceSecondsPerKm with zero distance returns zero`() {
        val pace = PaceCalculator.calculatePaceSecondsPerKm(distanceKm = 0.0, durationSeconds = 1500L)
        assertEquals(0.0, pace, delta)
    }

    @Test
    fun `calculatePaceSecondsPerKm with negative distance returns zero`() {
        val pace = PaceCalculator.calculatePaceSecondsPerKm(distanceKm = -5.0, durationSeconds = 1500L)
        assertEquals(0.0, pace, delta)
    }

    // --- Weekly Stats Tests ---
    private val zoneId = ZoneId.of("UTC") // Use a fixed timezone for predictable tests
    private val now = Instant.parse("2024-07-10T12:00:00Z") // A Wednesday

    @Test
    fun `calculateWeeklyStats with no runs returns zero stats`() {
        val stats = PaceCalculator.calculateWeeklyStats(emptyList(), now, zoneId)
        assertEquals(0.0, stats.weeklyTotalDistanceKm, delta)
        assertEquals(0.0, stats.weeklyAveragePaceSecondsPerKm, delta)
    }

    @Test
    fun `calculateWeeklyStats aggregates runs within current week (Locale US)`() {
        val locale = Locale.US // Week starts on Sunday

        val runOnSunday = createRun("2024-07-07T10:00:00Z", 5.0, 1500) // In week
        val runOnMonday = createRun("2024-07-08T10:00:00Z", 10.0, 3000) // In week
        val runOnSaturday = createRun("2024-07-13T10:00:00Z", 3.0, 900) // In week
        val runLastWeek = createRun("2024-07-06T10:00:00Z", 8.0, 2400) // Out of week
        val runNextWeek = createRun("2024-07-14T10:00:00Z", 6.0, 1800) // Out of week

        val allRuns = listOf(runOnSunday, runOnMonday, runOnSaturday, runLastWeek, runNextWeek)

        val stats = PaceCalculator.calculateWeeklyStats(allRuns, now, zoneId, locale)

        assertEquals(LocalDate.parse("2024-07-07"), stats.weekStartLocalDate)
        assertEquals(LocalDate.parse("2024-07-14"), stats.weekEndExclusiveLocalDate)

        val expectedDistance = 5.0 + 10.0 + 3.0
        val expectedDuration = 1500L + 3000L + 900L
        val expectedPace = expectedDuration / expectedDistance

        assertEquals(expectedDistance, stats.weeklyTotalDistanceKm, delta)
        assertEquals(expectedPace, stats.weeklyAveragePaceSecondsPerKm, delta)
    }

    @Test
    fun `calculateWeeklyStats aggregates runs within current week (Locale GERMANY)`() {
        val locale = Locale.GERMANY // Week starts on Monday

        val runOnSunday = createRun("2024-07-07T10:00:00Z", 5.0, 1500) // Out of week
        val runOnMonday = createRun("2024-07-08T10:00:00Z", 10.0, 3000) // In week
        val runOnSaturday = createRun("2024-07-13T10:00:00Z", 3.0, 900) // In week
        val runNextMonday = createRun("2024-07-15T10:00:00Z", 6.0, 1800) // Out of week

        val allRuns = listOf(runOnSunday, runOnMonday, runOnSaturday, runNextMonday)

        val stats = PaceCalculator.calculateWeeklyStats(allRuns, now, zoneId, locale)

        assertEquals(LocalDate.parse("2024-07-08"), stats.weekStartLocalDate)
        assertEquals(LocalDate.parse("2024-07-15"), stats.weekEndExclusiveLocalDate)

        val expectedDistance = 10.0 + 3.0
        val expectedDuration = 3000L + 900L
        val expectedPace = expectedDuration / expectedDistance

        assertEquals(expectedDistance, stats.weeklyTotalDistanceKm, delta)
        assertEquals(expectedPace, stats.weeklyAveragePaceSecondsPerKm, delta)
    }

    @Test
    fun `calculateWeeklyStats invariant check for average pace calculation`() {
        // This test ensures pace is sum(duration)/sum(distance) and not avg(pace).
        // Run 1: 10km @ 5:00/km (300s/km) -> 3000s duration
        val run1 = createRun("2024-07-08T10:00:00Z", 10.0, 3000)
        // Run 2: 5km @ 6:00/km (360s/km) -> 1800s duration
        val run2 = createRun("2024-07-09T10:00:00Z", 5.0, 1800)

        val allRuns = listOf(run1, run2)
        val stats = PaceCalculator.calculateWeeklyStats(allRuns, now, zoneId, Locale.US)

        val totalDistance = 15.0
        val totalDuration = 4800L

        // Correct pace = 4800 / 15 = 320 s/km (5:20/km)
        val expectedPace = 320.0

        // Incorrect pace (average of paces) = (300 + 360) / 2 = 330 s/km
        val incorrectPace = 330.0

        assertEquals(totalDistance, stats.weeklyTotalDistanceKm, delta)
        assertEquals(expectedPace, stats.weeklyAveragePaceSecondsPerKm, delta)
        assert(incorrectPace != stats.weeklyAveragePaceSecondsPerKm)
    }

    private fun createRun(dateTimeStr: String, distance: Double, duration: Long): Run {
        return Run(
            distanceKm = distance,
            durationSeconds = duration,
            dateTime = Instant.parse(dateTimeStr),
            location = "Test Location"
        )
    }
}
