package com.oaknroast.frontend.ui.components.storeInfo

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.ui.theme.TextPrimary
import com.oaknroast.frontend.ui.theme.TextSecondary

@Composable
internal fun TimeSelectorField(
    label: String,
    time: String,
    modifier: Modifier = Modifier,
    onTimeSelected: (String) -> Unit
) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity

    OutlinedButton(
        onClick = {
            if (activity == null) return@OutlinedButton

            val (initialHour, initialMinute) = parseHourMinute(time)

            val picker = MaterialTimePicker.Builder()
                .setTimeFormat(TimeFormat.CLOCK_24H)
                .setHour(initialHour)
                .setMinute(initialMinute)
                .setTitleText(label)
                .build()

            picker.addOnPositiveButtonClickListener {
                onTimeSelected(
                    "%02d:%02d".format(picker.hour, picker.minute)
                )
            }

            picker.show(activity.supportFragmentManager, "${label}_picker")
        },
        modifier = modifier.height(56.dp),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, OakOrange.copy(alpha = 0.25f)),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = OakOrange
        )
    ) {
        Column(
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.Center
        ) {
            SubtitleText(
                text = label,
                color = TextSecondary
            )
            BodyText(
                text = time,
                color = TextPrimary
            )
        }
    }
}

private fun parseHourMinute(value: String): Pair<Int, Int> {
    val parts = value.split(":")
    val hour = parts.getOrNull(0)?.toIntOrNull() ?: 0
    val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0
    return hour to minute
}
