package com.oaknroast.frontend.ui.components.cashier

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.text.SubtitleText
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerField(
    label: String? = null,
    selectedDate: String,
    placeholder: String = "Select Date",
    modifier: Modifier = Modifier,
    onDateSelected: (String) -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }

    Column(modifier = modifier) {
        if(label != null) {
            SubtitleText(text = label)
            Spacer(modifier = Modifier.height(6.dp))
        }

        SecondaryButton(
            text = if (selectedDate.isBlank()) placeholder else formatDisplayDate(selectedDate),
            onClick = { showDatePicker = true },
            modifier = Modifier.fillMaxWidth()
        )
    }

    if (showDatePicker) {
        val initialSelectedMillis = remember(selectedDate) {
            try {
                if (selectedDate.isNotBlank()) {
                    LocalDate.parse(selectedDate)
                        .atStartOfDay(ZoneOffset.UTC)
                        .toInstant()
                        .toEpochMilli()
                } else {
                    null
                }
            } catch (_: Exception) {
                null
            }
        }

        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialSelectedMillis
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                Row(
                    modifier = Modifier.padding(end = 8.dp, bottom = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        onClick = { showDatePicker = false },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Cancel",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    Button(
                        onClick = {
                            val millis = datePickerState.selectedDateMillis
                            if (millis != null) {
                                val localDate = Instant.ofEpochMilli(millis)
                                    .atZone(ZoneOffset.UTC)
                                    .toLocalDate()

                                onDateSelected(localDate.toString())
                            }
                            showDatePicker = false
                        },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "Select",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            },
            colors = DatePickerDefaults.colors(
                containerColor = Color.White
            )
        ) {
            DatePicker(
                state = datePickerState,
                showModeToggle = false,
                title = {
                    Text(
                        text = "Select date",
                        modifier = Modifier.padding(start = 24.dp, top = 20.dp, end = 24.dp),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                headline = {
                    val headlineText = datePickerState.selectedDateMillis?.let { millis ->
                        Instant.ofEpochMilli(millis)
                            .atZone(ZoneOffset.UTC)
                            .toLocalDate()
                            .format(DateTimeFormatter.ofPattern("dd MMM yyyy"))
                    } ?: "No date selected"

                    Text(
                        text = headlineText,
                        modifier = Modifier.padding(
                            start = 24.dp,
                            top = 8.dp,
                            end = 24.dp,
                            bottom = 12.dp
                        ),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                colors = DatePickerDefaults.colors(
                    containerColor = Color.White
                )
            )
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
private fun formatDisplayDate(date: String): String {
    return try {
        LocalDate.parse(date)
            .format(DateTimeFormatter.ofPattern("dd MMM yyyy"))
    } catch (_: Exception) {
        date
    }
}