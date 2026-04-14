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


        parsed.format(DateTimeFormatter.ofPattern("HH:mm"))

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
        dateTimeString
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