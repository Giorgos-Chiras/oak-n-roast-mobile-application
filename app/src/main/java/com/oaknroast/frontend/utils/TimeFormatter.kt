package com.oaknroast.frontend.utils

import android.os.Build
import androidx.annotation.RequiresApi
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*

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




fun formatDateTime(dateTimeString: String): String {
    return try {
        val parsed = LocalDateTime.parse(dateTimeString)

        val formatter = DateTimeFormatter.ofPattern(
            "dd MMM yyyy • HH:mm",
            Locale.getDefault()
        )

        parsed.format(formatter)
    } catch (e: Exception) {
        dateTimeString // fallback if parsing fails
    }
}

fun formatDate(date: String?): String {
    return try {
        if (date == null) return "No expiration"
        val parsed = LocalDate.parse(date)
        parsed.format(DateTimeFormatter.ofPattern("dd MMM yyyy"))
    } catch (e: Exception) {
        date ?: "No expiration"
    }
}