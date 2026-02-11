package com.riftrunner.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.riftrunner.data.RunRepository
import com.riftrunner.data.db.AppDatabase
import com.riftrunner.domain.PaceCalculator
import com.riftrunner.domain.Run
import com.riftrunner.domain.WeeklyStats
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale

// UI State for the Log Run screen
data class LogRunUiState(
    val distance: String = "",
    val duration: String = "", // Format: hh:mm:ss or mm:ss
    val dateTime: Instant = Instant.now(),
    val location: String = "",
    val distanceError: String? = null,
    val durationError: String? = null,
    val dateTimeError: String? = null,
    val isSaving: Boolean = false
)

class RunViewModel(application: Application) : AndroidViewModel(application) {

    private val runRepository: RunRepository

    init {
        val runDao = AppDatabase.getInstance(application).runDao()
        runRepository = RunRepository(runDao)
    }

    // --- History Screen State ---
    val allRuns: StateFlow<List<Run>> = runRepository.allRuns
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // --- Home Screen State ---
    val weeklyStats: StateFlow<WeeklyStats> = allRuns.combine(MutableStateFlow(Instant.now())) { runs, now ->
        PaceCalculator.calculateWeeklyStats(
            runs = runs,
            now = now,
            zoneId = ZoneId.systemDefault(),
            locale = Locale.getDefault()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WeeklyStats(
            weekStartLocalDate = LocalDate.now(),
            weekEndExclusiveLocalDate = LocalDate.now().plusDays(7),
            weeklyTotalDistanceKm = 0.0,
            weeklyAveragePaceSecondsPerKm = 0.0
        )
    )

    // --- Log Run Screen State ---
    private val _logRunUiState = MutableStateFlow(LogRunUiState())
    val logRunUiState: StateFlow<LogRunUiState> = _logRunUiState.asStateFlow()

    fun onDistanceChanged(distance: String) {
        _logRunUiState.update { it.copy(distance = distance, distanceError = null) }
    }

    fun onDurationChanged(duration: String) {
        // Allow only digits and colons
        val filtered = duration.filter { it.isDigit() || it == ':' }
        _logRunUiState.update { it.copy(duration = filtered, durationError = null) }
    }

    fun onDateTimeChanged(dateTime: Instant) {
        _logRunUiState.update { it.copy(dateTime = dateTime, dateTimeError = null) }
    }

    fun onLocationChanged(location: String) {
        _logRunUiState.update { it.copy(location = location) }
    }

    fun saveRun() {
        val currentState = _logRunUiState.value
        val now = Instant.now()

        val distanceKm = currentState.distance.toDoubleOrNull()
        val durationSeconds = parseDurationToSeconds(currentState.duration)
        val runDateTime = currentState.dateTime

        // Validation
        val isDistanceInvalid = distanceKm == null || distanceKm <= 0.0
        val isDurationInvalid = durationSeconds == null || durationSeconds <= 0L
        val isDateTimeInvalid = runDateTime.isAfter(now) // This covers both future and same-day-but-later cases

        if (isDistanceInvalid || isDurationInvalid || isDateTimeInvalid) {
            _logRunUiState.update {
                it.copy(
                    distanceError = if (isDistanceInvalid) "Distance must be a positive number." else null,
                    durationError = if (isDurationInvalid) "Duration must be a positive time." else null,
                    dateTimeError = if (isDateTimeInvalid) "Date and time cannot be in the future." else null
                )
            }
            return
        }

        // Create Run and save
        val newRun = Run(
            distanceKm = distanceKm!!,
            durationSeconds = durationSeconds!!,
            dateTime = runDateTime,
            location = currentState.location.trim()
        )

        viewModelScope.launch {
            _logRunUiState.update { it.copy(isSaving = true) }
            runRepository.insertRun(newRun)
            // Reset form state after successful save
            _logRunUiState.value = LogRunUiState()
        }
    }

    /**
     * Parses a duration string (e.g., "1:23:45", "25:30", "90") into total seconds.
     * Returns null if the format is invalid or empty.
     */
    private fun parseDurationToSeconds(durationStr: String): Long? {
        if (durationStr.isBlank()) return null
        val parts = durationStr.split(':').mapNotNull { it.toLongOrNull() }.reversed()
        if (parts.isEmpty() || parts.size > 3) return null

        var totalSeconds = 0L
        val multipliers = listOf(1L, 60L, 3600L)

        for (i in parts.indices) {
            // Validate that mm and ss parts are not >= 60
            if (i < 2 && parts[i] >= 60) return null
            totalSeconds += parts[i] * multipliers[i]
        }
        return totalSeconds.takeIf { it > 0 }
    }
}
