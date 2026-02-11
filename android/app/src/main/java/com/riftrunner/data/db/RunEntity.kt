package com.riftrunner.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.riftrunner.domain.Run
import java.time.Instant

/**
 * Room persistence model for Run. This is the canonical DB mapping.
 * epochMillis must round-trip with domain Instant.
 */
@Entity(
    tableName = "runs",
    indices = [Index(value = ["date_time_epoch_millis"], orders = [Index.Order.DESC])]
)
data class RunEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0,

    @ColumnInfo(name = "distance_km")
    val distanceKm: Double,

    @ColumnInfo(name = "duration_seconds")
    val durationSeconds: Long,

    @ColumnInfo(name = "date_time_epoch_millis")
    val dateTimeEpochMillis: Long,

    @ColumnInfo(name = "location")
    val location: String
)

/**
 * Maps a [RunEntity] from the data layer to a [Run] in the domain layer.
 */
fun RunEntity.toDomain(): Run {
    return Run(
        id = this.id,
        distanceKm = this.distanceKm,
        durationSeconds = this.durationSeconds,
        dateTime = Instant.ofEpochMilli(this.dateTimeEpochMillis),
        location = this.location
    )
}

/**
 * Maps a [Run] from the domain layer to a [RunEntity] in the data layer.
 */
fun Run.toEntity(): RunEntity {
    return RunEntity(
        id = this.id, // If id is 0, Room will treat it as a new entry and autogenerate an id.
        distanceKm = this.distanceKm,
        durationSeconds = this.durationSeconds,
        dateTimeEpochMillis = this.dateTime.toEpochMilli(),
        location = this.location
    )
}
