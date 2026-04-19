package com.oaknroast.frontend.ui.components.admin.dataManagement.storeInfo

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.model.StoreInfoDTOs.StoreInfoDTO
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.ui.theme.TextSecondary
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
private val CyprusZone: ZoneId = ZoneId.of("Asia/Nicosia")

private data class DaySchedule(
    val closed: Boolean,
    val open: LocalTime? = null,
    val close: LocalTime? = null
) {
    val adjustedOpen: LocalTime?
        get() = open?.plusHours(1)

    val adjustedClose: LocalTime?
        get() = close?.minusHours(1)
}

private data class NextOpening(
    val day: DayOfWeek,
    val time: LocalTime
)

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun StoreInfoManagementCard(
    item: StoreInfoDTO,
    onEditClick: () -> Unit,
    onForceCloseClick: () -> Unit,
    onForceOpenClick: () -> Unit,
    onClearOverrideClick: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    val statusTitle = if (item.isClosed) "Closed" else "Open"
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

                BodyText(
                    text = statusTitle,
                    color = if (item.isClosed) MaterialTheme.colorScheme.error else OakOrange
                )

                BodyText(
                    text = statusSubtitle,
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
                                        text = buildForceCloseHint(item.openingHours),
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
                                        text = buildAutomaticHint(item.openingHours),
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

@RequiresApi(Build.VERSION_CODES.O)
private fun buildStoreStatusSubtitle(
    isClosed: Boolean,
    statusOverride: String?,
    openingHours: String?
): String {
    val now = ZonedDateTime.now(CyprusZone)
    val today = now.dayOfWeek
    val currentTime = now.toLocalTime()
    val todaySchedule = getScheduleForDay(openingHours, today)

    return when (statusOverride?.uppercase()) {
        "FORCE_CLOSED" -> {
            val nextOpening = findNextOpening(openingHours, today)
            nextOpening?.let {
                "Closed until ${it.day.label()} at ${it.time.hhmm()}"
            } ?: "Closed until reopening"
        }

        "FORCE_OPEN" -> {
            if (todaySchedule?.open != null && todaySchedule.close != null) {
                val withinRegularHours =
                    !currentTime.isBefore(todaySchedule.open) &&
                            currentTime.isBefore(todaySchedule.close)

                if (withinRegularHours) {
                    "Open until ${todaySchedule.close.hhmm()}"
                } else {
                    "Open manually"
                }
            } else {
                "Open manually"
            }
        }

        else -> {
            if (isClosed) {
                when {
                    todaySchedule?.closed == false && todaySchedule.adjustedOpen != null ->
                        "Opens at ${todaySchedule.adjustedOpen!!.hhmm()}"

                    else -> {
                        val nextOpening = findNextOpening(openingHours, today)
                        nextOpening?.let {
                            "Opens ${it.day.label()} at ${it.time.hhmm()}"
                        } ?: "Closed"
                    }
                }
            } else {
                todaySchedule?.adjustedClose?.let {
                    "Closes at ${it.hhmm()}"
                } ?: "Closed today"
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
private fun buildForceCloseHint(openingHours: String?): String {
    val today = ZonedDateTime.now(CyprusZone).dayOfWeek
    val nextOpening = findNextOpening(openingHours, today)
    return nextOpening?.let {
        "Closed until ${it.day.label()} at ${it.time.hhmm()}"
    } ?: "Closed until reopening"
}

@RequiresApi(Build.VERSION_CODES.O)
private fun buildForceOpenHint(openingHours: String?): String {
    val now = ZonedDateTime.now(CyprusZone)
    val todaySchedule = getScheduleForDay(openingHours, now.dayOfWeek)

    return todaySchedule?.close?.let { close ->
        val withinRegularHours =
            todaySchedule.open != null &&
                    !now.toLocalTime().isBefore(todaySchedule.open) &&
                    now.toLocalTime().isBefore(close)

        if (withinRegularHours) {
            "Open until ${close.hhmm()}"
        } else {
            "Open manually"
        }
    } ?: "Open manually"
}

@RequiresApi(Build.VERSION_CODES.O)
private fun buildAutomaticHint(openingHours: String?): String {
    val now = ZonedDateTime.now(CyprusZone)
    val todaySchedule = getScheduleForDay(openingHours, now.dayOfWeek)

    return if (todaySchedule?.closed == false) {
        todaySchedule.adjustedClose?.let { "Follows schedule until ${it.hhmm()}" }
            ?: "Use normal schedule"
    } else {
        val nextOpening = findNextOpening(openingHours, now.dayOfWeek)
        nextOpening?.let {
            "Follows schedule, opens ${it.day.label()} at ${it.time.hhmm()}"
        } ?: "Use normal schedule"
    }
}

@RequiresApi(Build.VERSION_CODES.O)
private fun getScheduleForDay(
    openingHours: String?,
    targetDay: DayOfWeek
): DaySchedule? {
    if (openingHours.isNullOrBlank()) return null

    if (openingHours.equals("Closed", ignoreCase = true)) {
        return DaySchedule(closed = true)
    }

    return openingHours
        .split(",")
        .map { it.trim() }
        .firstNotNullOfOrNull { segment ->
            val parts = segment.split(" ", limit = 2)
            if (parts.size != 2) return@firstNotNullOfOrNull null

            val dayPart = parts[0].trim()
            val timePart = parts[1].trim()

            if (!matchesDay(dayPart, targetDay)) return@firstNotNullOfOrNull null

            if (timePart.equals("Closed", ignoreCase = true)) {
                return@firstNotNullOfOrNull DaySchedule(closed = true)
            }

            val times = timePart.split("-").map { it.trim() }
            if (times.size != 2) return@firstNotNullOfOrNull null

            runCatching {
                DaySchedule(
                    closed = false,
                    open = LocalTime.parse(times[0]),
                    close = LocalTime.parse(times[1])
                )
            }.getOrNull()
        }
}

@RequiresApi(Build.VERSION_CODES.O)
private fun findNextOpening(
    openingHours: String?,
    fromDayExclusive: DayOfWeek
): NextOpening? {
    for (offset in 1..7) {
        val day = fromDayExclusive.plus(offset.toLong())
        val schedule = getScheduleForDay(openingHours, day)
        if (schedule?.closed == false && schedule.adjustedOpen != null) {
            return NextOpening(day, schedule.adjustedOpen!!)
        }
    }
    return null
}

@RequiresApi(Build.VERSION_CODES.O)
private fun matchesDay(dayPart: String, targetDay: DayOfWeek): Boolean {
    if (!dayPart.contains("-")) {
        return parseDay(dayPart) == targetDay
    }

    val range = dayPart.split("-")
    if (range.size != 2) return false

    val start = parseDay(range[0].trim()) ?: return false
    val end = parseDay(range[1].trim()) ?: return false

    val current = targetDay.value
    val startValue = start.value
    val endValue = end.value

    return if (startValue <= endValue) {
        current in startValue..endValue
    } else {
        current >= startValue || current <= endValue
    }
}

@RequiresApi(Build.VERSION_CODES.O)
private fun parseDay(value: String): DayOfWeek? {
    return when (value) {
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

@RequiresApi(Build.VERSION_CODES.O)
private fun LocalTime.hhmm(): String =
    format(DateTimeFormatter.ofPattern("HH:mm"))

@RequiresApi(Build.VERSION_CODES.O)
private fun DayOfWeek.label(): String =
    when (this) {
        DayOfWeek.MONDAY -> "Monday"
        DayOfWeek.TUESDAY -> "Tuesday"
        DayOfWeek.WEDNESDAY -> "Wednesday"
        DayOfWeek.THURSDAY -> "Thursday"
        DayOfWeek.FRIDAY -> "Friday"
        DayOfWeek.SATURDAY -> "Saturday"
        DayOfWeek.SUNDAY -> "Sunday"
    }