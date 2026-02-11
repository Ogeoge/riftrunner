package com.riftrunner.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.DatePicker
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.riftrunner.ui.components.ErrorText
import com.riftrunner.ui.components.LabeledTextField
import com.riftrunner.ui.components.PrimaryButton
import com.riftrunner.ui.theme.RiftRunnerTheme
import com.riftrunner.ui.viewmodel.RunViewModel
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Calendar

@Composable
fun LogRunScreen(
    viewModel: RunViewModel,
    onRunLogged: () -> Unit
) {
    val uiState by viewModel.logRunUiState.collectAsStateWithLifecycle()

    // Effect to trigger navigation when a run is successfully logged.
    // A successful log is detected by the state being reset by the ViewModel.
    var wasSaving by remember { mutableStateOf(false) }
    LaunchedEffect(uiState.isSaving) {
        if (wasSaving && !uiState.isSaving && uiState.distanceError == null && uiState.durationError == null && uiState.dateTimeError == null) {
            onRunLogged()
        }
        wasSaving = uiState.isSaving
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Log a New Run",
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(24.dp))

            LabeledTextField(
                value = uiState.distance,
                onValueChange = viewModel::onDistanceChanged,
                label = "Distance (km)",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = uiState.distanceError != null,
                errorMessage = uiState.distanceError
            )

            Spacer(modifier = Modifier.height(16.dp))

            LabeledTextField(
                value = uiState.duration,
                onValueChange = viewModel::onDurationChanged,
                label = "Duration (hh:mm:ss)",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                isError = uiState.durationError != null,
                errorMessage = uiState.durationError
            )

            Spacer(modifier = Modifier.height(16.dp))

            DateTimePicker(uiState = uiState, viewModel = viewModel)

            Spacer(modifier = Modifier.height(16.dp))

            LabeledTextField(
                value = uiState.location,
                onValueChange = viewModel::onLocationChanged,
                label = "Location",
                singleLine = false
            )

            Spacer(modifier = Modifier.height(32.dp))

            PrimaryButton(
                text = if (uiState.isSaving) "Saving..." else "Save Run",
                onClick = viewModel::saveRun,
                enabled = !uiState.isSaving
            )
        }
    }
}

@Composable
private fun DateTimePicker(
    uiState: com.riftrunner.ui.viewmodel.LogRunUiState,
    viewModel: RunViewModel
) {
    val context = LocalContext.current

    val calendar = Calendar.getInstance()
    calendar.timeInMillis = uiState.dateTime.toEpochMilli()

    val showDatePicker = remember { mutableStateOf(false) }
    val showTimePicker = remember { mutableStateOf(false) }

    val dateSetListener = DatePickerDialog.OnDateSetListener { _: DatePicker, year: Int, month: Int, dayOfMonth: Int ->
        calendar.set(Calendar.YEAR, year)
        calendar.set(Calendar.MONTH, month)
        calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
        showTimePicker.value = true // Chain to time picker
    }

    val datePickerDialog = DatePickerDialog(
        context,
        dateSetListener,
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )
    datePickerDialog.datePicker.maxDate = System.currentTimeMillis() // Cannot select future date
    datePickerDialog.setOnDismissListener { showDatePicker.value = false }

    val timePickerDialog = TimePickerDialog(
        context,
        { _, hourOfDay, minute ->
            calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
            calendar.set(Calendar.MINUTE, minute)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)
            viewModel.onDateTimeChanged(calendar.toInstant())
            showTimePicker.value = false
        },
        calendar.get(Calendar.HOUR_OF_DAY),
        calendar.get(Calendar.MINUTE),
        true // 24-hour view
    )
    timePickerDialog.setOnDismissListener { showTimePicker.value = false }

    if (showDatePicker.value) {
        datePickerDialog.show()
    }
    if (showTimePicker.value) {
        timePickerDialog.show()
    }

    val zonedDateTime = uiState.dateTime.atZone(ZoneId.systemDefault())
    val dateFormatter = remember { DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM) }
    val timeFormatter = remember { DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT) }

    Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = { showDatePicker.value = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Text(zonedDateTime.format(dateFormatter))
                Text(zonedDateTime.format(timeFormatter))
            }
        }
        if (uiState.dateTimeError != null) {
            ErrorText(
                text = uiState.dateTimeError,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }
    }
}


@Preview(showBackground = true)
@Composable
fun LogRunScreenPreview() {
    RiftRunnerTheme {
        // This is a simplified preview and does not use a real ViewModel.
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Log a New Run",
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))

                LabeledTextField(
                    value = "10.0",
                    onValueChange = {},
                    label = "Distance (km)"
                )

                Spacer(modifier = Modifier.height(16.dp))

                LabeledTextField(
                    value = "55:30",
                    onValueChange = {},
                    label = "Duration (hh:mm:ss)",
                    isError = true,
                    errorMessage = "Duration must be a positive time."
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedButton(onClick = {}, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Text("Jan 1, 2024")
                        Text("10:30 AM")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                LabeledTextField(
                    value = "Central Park",
                    onValueChange = {},
                    label = "Location",
                    singleLine = false
                )

                Spacer(modifier = Modifier.height(32.dp))

                PrimaryButton(text = "Save Run", onClick = {})
            }
        }
    }
}
