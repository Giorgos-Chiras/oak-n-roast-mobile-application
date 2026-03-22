package com.oaknroast.frontend.utils

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
fun mapPickupOptionToDateTime(pickupOption: String): String {
    val now = LocalDateTime.now()

    val pickupDateTime = when (pickupOption) {
        "ASAP" -> now.plusMinutes(10)
        "In 15 min" -> now.plusMinutes(15)
        "In 30 min" -> now.plusMinutes(30)
        "In 45 min" -> now.plusMinutes(45)
        "In 1 hour" -> now.plusHours(1)
        else -> now.plusMinutes(15)
    }

    return pickupDateTime.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
}