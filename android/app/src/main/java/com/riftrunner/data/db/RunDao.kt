package com.riftrunner.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for the runs table.
 */
@Dao
interface RunDao {

    /**
     * Inserts a run into the database. If the run already exists, replaces it.
     *
     * @param run the run to be inserted.
     * @return the id of the inserted run.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(run: RunEntity): Long

    /**
     * Observes a list of all runs from the table, sorted by date in descending order.
     *
     * @return a flow of list of all runs.
     */
    @Query("SELECT * FROM runs ORDER BY date_time_epoch_millis DESC")
    fun getAllSortedByDateDesc(): Flow<List<RunEntity>>

    /**
     * Observes a list of runs within a given date range.
     *
     * @param startEpochMillis The start of the time range (inclusive).
     * @param endEpochMillis The end of the time range (exclusive).
     * @return a flow of list of runs within the specified range.
     */
    @Query("SELECT * FROM runs WHERE date_time_epoch_millis >= :startEpochMillis AND date_time_epoch_millis < :endEpochMillis")
    fun getRunsBetween(startEpochMillis: Long, endEpochMillis: Long): Flow<List<RunEntity>>
}
