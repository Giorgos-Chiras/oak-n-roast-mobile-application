package com.oaknroast.frontend.utils

import android.annotation.SuppressLint
import android.os.Build
import androidx.annotation.RequiresApi
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
fun formatPickupTime(raw: String?): String {
    if (raw.isNullOrBlank()) return "-"

    return try {
        val parsed = LocalDateTime.parse(raw)
        val today = LocalDate.now()

        val dayLabel = when (parsed.toLocalDate()) {
            today -> "Today"
            today.plusDays(1) -> "Tomorrow"
            else -> parsed.format(DateTimeFormatter.ofPattern("EEE, d MMM"))
        }

        val timeLabel = parsed.format(DateTimeFormatter.ofPattern("HH:mm"))

        "$dayLabel, $timeLabel"
    } catch (e: Exception) {
        raw
    }
}