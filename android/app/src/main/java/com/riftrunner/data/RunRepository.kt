package com.riftrunner.data

import com.riftrunner.data.db.RunDao
import com.riftrunner.data.db.toDomain
import com.riftrunner.data.db.toEntity
import com.riftrunner.domain.Run
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Repository that provides a single source of truth for run data.
 * It abstracts data sources from the rest of the app and handles mapping
 * between data models and domain models.
 *
 * @param runDao The Data Access Object for run data.
 */
class RunRepository(private val runDao: RunDao) {

    /**
     * A flow of all runs from the database, sorted by date in descending order.
     * The list is automatically updated when the underlying data changes.
     */
    val allRuns: Flow<List<Run>> = runDao.getAllSortedByDateDesc().map { entities ->
        entities.map { it.toDomain() }
    }

    /**
     * Inserts a new run into the database.
     *
     * @param run The domain model of the run to be inserted.
     */
    suspend fun insertRun(run: Run) {
        runDao.insert(run.toEntity())
    }

    /**
     * Simulates the health check endpoint required by the contract for local services.
     * Since this is an offline app, this will always return true, indicating the
     * "local service" (the database) is available.
     * @return true, indicating the service is healthy.
     */
    fun healthCheck(): Boolean {
        // In a real app this might check DB connection or other dependencies.
        // For this offline app, it's a contract fulfillment placeholder.
        return true
    }
}
