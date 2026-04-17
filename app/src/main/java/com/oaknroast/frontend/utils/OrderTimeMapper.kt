package com.oaknroast.frontend.utils

import OrderDTO
import android.os.Build
import androidx.annotation.RequiresApi
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter



@RequiresApi(Build.VERSION_CODES.O)
fun formatOrderDateTime(date: String?): String {
    return try {
        if (date == null) return "-"
        val parsed = LocalDateTime.parse(date)
        parsed.format(DateTimeFormatter.ofPattern("dd MMM yyyy • HH:mm"))
    } catch (e: Exception) {
        date ?: "-"
    }
}


@RequiresApi(Build.VERSION_CODES.O)
fun OrderDTO.isTodayOrder(): Boolean {
    return try {
        if (createdAt == null) return false
        LocalDateTime.parse(createdAt).toLocalDate() == LocalDate.now()
    } catch (e: Exception) {
        false
    }
}

@RequiresApi(Build.VERSION_CODES.O)
fun OrderDTO.isOnDate(date: String): Boolean {
    return try {
        val created = createdAt ?: return false
        LocalDateTime.parse(created).toLocalDate() == LocalDate.parse(date)
    } catch (_: Exception) {
        false
    }
}

@RequiresApi(Build.VERSION_CODES.O)
fun OrderDTO.createdAtMillis(): Long {
    return try {
        if (createdAt == null) return Long.MIN_VALUE
        LocalDateTime.parse(createdAt)
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    } catch (e: Exception) {
        Long.MIN_VALUE
    }
}

fun OrderDTO.isCompletedOrCancelled(): Boolean {
    return orderStatus.equals("COMPLETED", ignoreCase = true) ||
            orderStatus.equals("CANCELLED", ignoreCase = true)
}

@RequiresApi(Build.VERSION_CODES.O)
fun List<OrderDTO>.sortForCashier(): List<OrderDTO> {
    return sortedWith(
        compareBy<OrderDTO> { it.isCompletedOrCancelled() }
            .thenByDescending { it.createdAtMillis() }
    )
}