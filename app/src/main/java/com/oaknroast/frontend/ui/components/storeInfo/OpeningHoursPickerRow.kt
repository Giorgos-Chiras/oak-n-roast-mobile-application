package com.oaknroast.frontend.ui.components.storeInfo

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OakOrange
import java.time.LocalTime

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun OpeningHoursPickerRow(
    label: String,
    isClosed: Boolean,
    onClosedChange: (Boolean) -> Unit,
    openTime: String,
    closeTime: String,
    onOpenTimeChange: (String) -> Unit,
    onCloseTimeChange: (String) -> Unit
) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity

    fun showTimePicker(
        currentValue: String,
        onTimeSelected: (String) -> Unit
    ) {
        val parsedTime = runCatching { LocalTime.parse(currentValue) }.getOrNull()

        if (activity == null) return

        val picker = MaterialTimePicker.Builder()
            .setTimeFormat(TimeFormat.CLOCK_24H)
            .setHour(parsedTime?.hour ?: 9)
            .setMinute(parsedTime?.minute ?: 0)
            .setInputMode(MaterialTimePicker.INPUT_MODE_KEYBOARD)
            .build()

        picker.addOnPositiveButtonClickListener {
            onTimeSelected(String.format("%02d:%02d", picker.hour, picker.minute))
        }

        picker.show(activity.supportFragmentManager, "time_picker_$label")
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TitleText(
                text = label,
                modifier = Modifier.weight(1f)
            )

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                SubtitleText(text = "Closed")
                Spacer(modifier = Modifier.width(6.dp))

                Switch(
                    checked = isClosed,
                    onCheckedChange = onClosedChange,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = OakOrange,
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = Color(0xFFBDBDBD),
                        checkedBorderColor = Color.Transparent,
                        uncheckedBorderColor = Color.Transparent
                    )
                )
            }
        }

        if (!isClosed) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TimePickerCard(
                    label = "Opens",
                    time = openTime,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        showTimePicker(openTime, onOpenTimeChange)
                    }
                )

                TimePickerCard(
                    label = "Closes",
                    time = closeTime,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        showTimePicker(closeTime, onCloseTimeChange)
                    }
                )
            }
        }
    }
}

@Composable
private fun TimePickerCard(
    label: String,
    time: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant
        ),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            BodyText(
                text = label,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            TitleText(
                text = time,
                style = MaterialTheme.typography.titleLarge
            )
        }
    }
}