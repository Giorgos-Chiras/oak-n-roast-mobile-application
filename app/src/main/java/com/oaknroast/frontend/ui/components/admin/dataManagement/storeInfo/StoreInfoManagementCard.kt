package com.oaknroast.frontend.ui.components.admin.dataManagement.storeInfo

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.model.StoreInfoDTOs.StoreInfoDTO
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.ui.theme.TextSecondary
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

@Composable
fun StoreInfoManagementCard(
    item: StoreInfoDTO,
    onEditClick: () -> Unit,
    onForceCloseClick: () -> Unit,
    onForceOpenClick: () -> Unit,
    onClearOverrideClick: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    val statusTitle = when {
        item.isClosed -> "Closed"
        else -> "Open"
    }

    val statusSubtitle = remember(item.isClosed, item.statusOverride, item.openingHours) {
        buildStoreStatusSubtitle(
            isClosed = item.isClosed,
            statusOverride = item.statusOverride,
            openingHours = item.openingHours
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TitleText(text = item.name ?: "Store")

                Text(
                    text = statusTitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (item.isClosed) {
                        MaterialTheme.colorScheme.error
                    } else {
                        OakOrange
                    }
                )

                Text(
                    text = statusSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box {
                    OutlinedButton(
                        onClick = { showMenu = true },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, OakOrange.copy(alpha = 0.22f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = OakOrange
                        )
                    ) {
                        Text("Status")
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = null
                        )
                    }

                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false },
                        shape = RoundedCornerShape(16.dp),
                        containerColor = Color.White
                    ) {
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text("Force Close")
                                    Text(
                                        "Close until next day",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            onClick = {
                                showMenu = false
                                onForceCloseClick()
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        )

                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text("Force Open")
                                    Text(
                                        text = buildForceOpenHint(item.openingHours),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            onClick = {
                                showMenu = false
                                onForceOpenClick()
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.LockOpen,
                                    contentDescription = null,
                                    tint = OakOrange
                                )
                            }
                        )

                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text("Automatic")
                                    Text(
                                        "Use normal schedule",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            onClick = {
                                showMenu = false
                                onClearOverrideClick()
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Autorenew,
                                    contentDescription = null,
                                    tint = TextSecondary
                                )
                            }
                        )
                    }
                }

                IconButton(onClick = onEditClick) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit"
                    )
                }
            }
        }
    }
}

private fun buildStoreStatusSubtitle(
    isClosed: Boolean,
    statusOverride: String?,
    openingHours: String?
): String {
    val schedule = getTodaySchedule(openingHours) ?: return if (isClosed) {
        "Closed"
    } else {
        "Open"
    }

    return when (statusOverride?.uppercase()) {
        "FORCE_CLOSED" -> "Closed until next day"
        "FORCE_OPEN" -> {
            if (schedule.realClose == null) {
                "Open until next day"
            } else {
                "Open until ${schedule.realClose.formatAsHourMinute()}"
            }
        }
        else -> {
            if (isClosed) {
                when {
                    schedule.isClosedAllDay -> "Closed today"
                    schedule.adjustedOpen != null -> "Opens at ${schedule.adjustedOpen.formatAsHourMinute()}"
                    else -> "Closed"
                }
            } else {
                when {
                    schedule.adjustedClose != null -> "Closes at ${schedule.adjustedClose.formatAsHourMinute()}"
                    else -> "Open"
                }
            }
        }
    }
}

private data class TodayScheduleInfo(
    val isClosedAllDay: Boolean,
    val realOpen: LocalTime?,
    val realClose: LocalTime?,
    val adjustedOpen: LocalTime?,
    val adjustedClose: LocalTime?
)

@RequiresApi(Build.VERSION_CODES.O)
private fun getTodaySchedule(openingHours: String?): TodayScheduleInfo? {
    if (openingHours.isNullOrBlank()) return null

    val zone = ZoneId.of("Asia/Nicosia")
    val today = ZonedDateTime.now(zone).dayOfWeek

    if (openingHours.equals("Closed", ignoreCase = true)) {
        return TodayScheduleInfo(
            isClosedAllDay = true,
            realOpen = null,
            realClose = null,
            adjustedOpen = null,
            adjustedClose = null
        )
    }

    val segments = openingHours.split(",")

    for (segment in segments) {
        val parts = segment.trim().split(" ", limit = 2)
        if (parts.size != 2) continue

        val dayPart = parts[0].trim()
        val timePart = parts[1].trim()

        if (!matchesDayFrontend(dayPart, today)) continue

        if (timePart.equals("Closed", ignoreCase = true)) {
            return TodayScheduleInfo(
                isClosedAllDay = true,
                realOpen = null,
                realClose = null,
                adjustedOpen = null,
                adjustedClose = null
            )
        }

        val range = timePart.split("-")
        if (range.size != 2) return null

        return try {
            val realOpen = LocalTime.parse(range[0].trim())
            val realClose = LocalTime.parse(range[1].trim())

            TodayScheduleInfo(
                isClosedAllDay = false,
                realOpen = realOpen,
                realClose = realClose,
                adjustedOpen = realOpen.plusHours(1),
                adjustedClose = realClose.minusHours(1)
            )
        } catch (_: Exception) {
            null
        }
    }

    return null
}

private fun matchesDayFrontend(dayPart: String, currentDay: DayOfWeek): Boolean {
    return when {
        dayPart.contains("-") -> {
            val range = dayPart.split("-")
            if (range.size != 2) return false

            val start = parseDayFrontend(range[0].trim()) ?: return false
            val end = parseDayFrontend(range[1].trim()) ?: return false

            isDayInRangeFrontend(currentDay, start, end)
        }
        else -> {
            val singleDay = parseDayFrontend(dayPart.trim()) ?: return false
            currentDay == singleDay
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
private fun parseDayFrontend(day: String): DayOfWeek? {
    return when (day) {
        "Mon" -> DayOfWeek.MONDAY
        "Tue" -> DayOfWeek.TUESDAY
        "Wed" -> DayOfWeek.WEDNESDAY
        "Thu" -> DayOfWeek.THURSDAY
        "Fri" -> DayOfWeek.FRIDAY
        "Sat" -> DayOfWeek.SATURDAY
        "Sun" -> DayOfWeek.SUNDAY
        else -> null
    }
}

private fun isDayInRangeFrontend(
    current: DayOfWeek,
    start: DayOfWeek,
    end: DayOfWeek
): Boolean {
    val currentValue = current.value
    val startValue = start.value
    val endValue = end.value

    return if (startValue <= endValue) {
        currentValue in startValue..endValue
    } else {
        currentValue >= startValue || currentValue <= endValue
    }
}

private fun LocalTime.formatAsHourMinute(): String {
    return this.format(DateTimeFormatter.ofPattern("HH:mm"))
}

private fun buildForceOpenHint(openingHours: String?): String {
    val schedule = getTodaySchedule(openingHours)
    return when {
        schedule?.realClose != null -> "Open until ${schedule.realClose.formatAsHourMinute()}"
        else -> "Open until closing time"
    }
}