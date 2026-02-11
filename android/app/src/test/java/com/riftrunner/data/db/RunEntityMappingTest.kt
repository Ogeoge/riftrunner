package com.riftrunner.data.db

import com.riftrunner.domain.Run
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant

/**
 * Unit tests for the mapping functions between [RunEntity] and [Run].
 * These tests ensure that data is correctly converted between the data layer and domain layer,
 * satisfying the mapping invariant from the contract.
 */
class RunEntityMappingTest {

    // Using a specific instant with millisecond precision for deterministic tests.
    private val testInstant = Instant.parse("2023-10-27T10:15:30.123Z")
    private val testEpochMillis = testInstant.toEpochMilli()

    private val domainRun = Run(
        id = 1L,
        distanceKm = 10.2,
        durationSeconds = 3625, // 1 hour, 25 seconds
        dateTime = testInstant,
        location = "Test Location"
    )

    private val runEntity = RunEntity(
        id = 1L,
        distanceKm = 10.2,
        durationSeconds = 3625,
        dateTimeEpochMillis = testEpochMillis,
        location = "Test Location"
    )

    @Test
    fun `toDomain correctly maps RunEntity to Run`() {
        val mappedRun = runEntity.toDomain()

        assertEquals(domainRun.id, mappedRun.id)
        assertEquals(domainRun.distanceKm, mappedRun.distanceKm, 0.0)
        assertEquals(domainRun.durationSeconds, mappedRun.durationSeconds)
        assertEquals(domainRun.dateTime, mappedRun.dateTime)
        assertEquals(domainRun.location, mappedRun.location)
    }

    @Test
    fun `toEntity correctly maps Run to RunEntity`() {
        val mappedEntity = domainRun.toEntity()

        assertEquals(runEntity.id, mappedEntity.id)
        assertEquals(runEntity.distanceKm, mappedEntity.distanceKm, 0.0)
        assertEquals(runEntity.durationSeconds, mappedEntity.durationSeconds)
        assertEquals(runEntity.dateTimeEpochMillis, mappedEntity.dateTimeEpochMillis)
        assertEquals(runEntity.location, mappedEntity.location)
    }

    @Test
    fun `mapping round-trip preserves data integrity`() {
        // 1. Start with a domain model
        val originalRun = Run(
            id = 42L,
            distanceKm = 5.0,
            durationSeconds = 1500, // 25 minutes
            dateTime = testInstant,
            location = "City Park"
        )

        // 2. Convert to entity and then back to domain
        val roundTrippedRun = originalRun.toEntity().toDomain()

        // 3. Assert that the object is identical after the round trip
        // This confirms that epochMillis <-> Instant conversion is lossless at millisecond precision.
        assertEquals(originalRun, roundTrippedRun)
    }
}
