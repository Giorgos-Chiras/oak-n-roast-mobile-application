package com.oaknroast.frontend.utils

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

fun mapPickupOptionToDateTime(pickupOption: String): String {
    val now = LocalDateTime.now()

    val pickupDateTime = when (pickupOption) {
        "ASAP" -> now.plusMinutes(10)
        "15 min" -> now.plusMinutes(15)
        "30 min" -> now.plusMinutes(30)
        "45 min" -> now.plusMinutes(45)
        "1 hour" -> now.plusHours(1)
        else -> now.plusMinutes(15)
    }

    return pickupDateTime.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
}