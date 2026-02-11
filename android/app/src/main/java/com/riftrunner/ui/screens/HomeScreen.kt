package com.riftrunner.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.riftrunner.ui.components.StatCard
import com.riftrunner.ui.theme.RiftRunnerTheme
import com.riftrunner.ui.viewmodel.RunViewModel
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun HomeScreen(viewModel: RunViewModel) {
    val weeklyStats by viewModel.weeklyStats.collectAsStateWithLifecycle()

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Weekly Summary",
                style = MaterialTheme.typography.displaySmall,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))

            val dateFormatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
            val weekStartStr = weeklyStats.weekStartLocalDate.format(dateFormatter)
            val weekEndStr = weeklyStats.weekEndExclusiveLocalDate.minusDays(1).format(dateFormatter)

            Text(
                text = "$weekStartStr - $weekEndStr",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
            Spacer(modifier = Modifier.height(32.dp))

            val totalDistance = weeklyStats.weeklyTotalDistanceKm
            val distanceString = String.format("%.1f", totalDistance)

            StatCard(
                title = "Total Distance",
                value = distanceString,
                unit = "km"
            )

            Spacer(modifier = Modifier.height(16.dp))

            val avgPaceSeconds = weeklyStats.weeklyAveragePaceSecondsPerKm
            val paceString = if (totalDistance > 0 && avgPaceSeconds.isFinite()) {
                val totalSeconds = avgPaceSeconds.toInt()
                val minutes = totalSeconds / 60
                val seconds = totalSeconds % 60
                "%d:%02d".format(minutes, seconds)
            } else {
                "--:--"
            }

            StatCard(
                title = "Average Pace",
                value = paceString,
                unit = "/km"
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    RiftRunnerTheme {
        // This is a simplified preview and does not use a real ViewModel.
        // We'll manually construct a view similar to HomeScreen.
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Weekly Summary",
                    style = MaterialTheme.typography.displaySmall,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Jan 1, 2024 - Jan 7, 2024",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
                Spacer(modifier = Modifier.height(32.dp))

                StatCard(
                    title = "Total Distance",
                    value = "42.2",
                    unit = "km"
                )

                Spacer(modifier = Modifier.height(16.dp))

                StatCard(
                    title = "Average Pace",
                    value = "5:15",
                    unit = "/km"
                )
            }
        }
    }
}
