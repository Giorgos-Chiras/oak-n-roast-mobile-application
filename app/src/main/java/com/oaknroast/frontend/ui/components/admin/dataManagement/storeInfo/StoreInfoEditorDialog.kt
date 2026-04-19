
package com.oaknroast.frontend.ui.components.admin.dataManagement.storeInfo
import android.annotation.SuppressLint
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.oaknroast.frontend.ui.components.ModernSectionCard
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.text.*
import com.oaknroast.frontend.ui.theme.OakOrange
import java.math.BigDecimal
import java.time.LocalTime

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun StoreInfoEditorDialog(
    title: String,
    confirmText: String,
    initialAddress: String,
    initialOpeningHours: String,
    initialCashbackRate: String,
    initialPhoneNumber: String,
    initialEmailAddress: String,
    isSaving: Boolean,
    errorMessage: String? = null,
    onDismiss: () -> Unit,
    onConfirm: (
        address: String,
        openingHours: String,
        cashbackRate: String,
        phoneNumber: String,
        emailAddress: String
    ) -> Unit
) {
    var address by remember { mutableStateOf(initialAddress) }
    var cashbackRate by remember { mutableStateOf(initialCashbackRate) }
    var phoneNumber by remember { mutableStateOf(initialPhoneNumber) }
    var emailAddress by remember { mutableStateOf(initialEmailAddress) }

    var monFriClosed by remember { mutableStateOf(false) }
    var monFriOpen by remember { mutableStateOf("06:00") }
    var monFriClose by remember { mutableStateOf("17:00") }

    var saturdayClosed by remember { mutableStateOf(false) }
    var saturdayOpen by remember { mutableStateOf("07:00") }
    var saturdayClose by remember { mutableStateOf("17:00") }

    var sundayClosed by remember { mutableStateOf(false) }
    var sundayOpen by remember { mutableStateOf("08:00") }
    var sundayClose by remember { mutableStateOf("14:00") }

    var localValidationMessage by remember { mutableStateOf<String?>(null) }

    var pickerTarget by remember { mutableStateOf<TimePickerTarget?>(null) }
    var pickerHour by remember { mutableIntStateOf(9) }
    var pickerMinute by remember { mutableIntStateOf(0) }

    LaunchedEffect(
        initialAddress,
        initialOpeningHours,
        initialCashbackRate,
        initialPhoneNumber,
        initialEmailAddress
    ) {
        address = initialAddress
        cashbackRate = initialCashbackRate
        phoneNumber = initialPhoneNumber
        emailAddress = initialEmailAddress

        val parsed = parseOpeningHoursStructured(initialOpeningHours)
        monFriClosed = parsed.monFri.isClosed
        monFriOpen = parsed.monFri.openTime
        monFriClose = parsed.monFri.closeTime
        saturdayClosed = parsed.saturday.isClosed
        saturdayOpen = parsed.saturday.openTime
        saturdayClose = parsed.saturday.closeTime
        sundayClosed = parsed.sunday.isClosed
        sundayOpen = parsed.sunday.openTime
        sundayClose = parsed.sunday.closeTime
    }

    fun openTimePicker(target: TimePickerTarget, currentValue: String) {
        val parsed = runCatching { LocalTime.parse(currentValue) }.getOrNull()
        pickerHour = parsed?.hour ?: 9
        pickerMinute = parsed?.minute ?: 0
        pickerTarget = target
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = true)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = Color.White,
            tonalElevation = 0.dp,
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        TitleText(text = title)
                        Spacer(modifier = Modifier.height(4.dp))
                        SubtitleText(text = "Update store address, contact info, hours, and cashback")
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = OakOrange
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                ModernSectionCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        TextField(
                            value = address,
                            onValueChange = {
                                address = it
                                localValidationMessage = null
                            },
                            label = "Address",
                            modifier = Modifier.fillMaxWidth()
                        )

                        TextField(
                            value = phoneNumber,
                            onValueChange = {
                                phoneNumber = it
                                localValidationMessage = null
                            },
                            label = "Phone Number",
                            modifier = Modifier.fillMaxWidth()
                        )

                        TextField(
                            value = emailAddress,
                            onValueChange = {
                                emailAddress = it
                                localValidationMessage = null
                            },
                            label = "Email Address",
                            modifier = Modifier.fillMaxWidth()
                        )

                        NumberTextField(
                            value = cashbackRate,
                            onValueChange = {
                                cashbackRate = it
                                localValidationMessage = null
                            },
                            label = "Cashback Rate (%)",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                ModernSectionCard {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        TitleText(text = "Opening Hours")
                        SubtitleText(text = "Choose times or mark a day group as closed")

                        OpeningHoursPickerRow(
                            label = "Mon - Fri",
                            isClosed = monFriClosed,
                            onClosedChange = {
                                monFriClosed = it
                                localValidationMessage = null
                            },
                            openTime = monFriOpen,
                            closeTime = monFriClose,
                            onOpenTimeClick = {
                                openTimePicker(TimePickerTarget.MonFriOpen, monFriOpen)
                            },
                            onCloseTimeClick = {
                                openTimePicker(TimePickerTarget.MonFriClose, monFriClose)
                            }
                        )

                        OpeningHoursPickerRow(
                            label = "Saturday",
                            isClosed = saturdayClosed,
                            onClosedChange = {
                                saturdayClosed = it
                                localValidationMessage = null
                            },
                            openTime = saturdayOpen,
                            closeTime = saturdayClose,
                            onOpenTimeClick = {
                                openTimePicker(TimePickerTarget.SaturdayOpen, saturdayOpen)
                            },
                            onCloseTimeClick = {
                                openTimePicker(TimePickerTarget.SaturdayClose, saturdayClose)
                            }
                        )

                        OpeningHoursPickerRow(
                            label = "Sunday",
                            isClosed = sundayClosed,
                            onClosedChange = {
                                sundayClosed = it
                                localValidationMessage = null
                            },
                            openTime = sundayOpen,
                            closeTime = sundayClose,
                            onOpenTimeClick = {
                                openTimePicker(TimePickerTarget.SundayOpen, sundayOpen)
                            },
                            onCloseTimeClick = {
                                openTimePicker(TimePickerTarget.SundayClose, sundayClose)
                            }
                        )
                    }
                }

                val combinedError = localValidationMessage ?: errorMessage
                if (!combinedError.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = combinedError,
                        color = Color(0xFFC62828),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SecondaryButton(
                        text = "Cancel",
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    )

                    PrimaryButton(
                        text = if (isSaving) "Saving..." else confirmText,
                        onClick = {
                            val parsedCashback = cashbackRate.toBigDecimalOrNull()

                            localValidationMessage = when {
                                address.isBlank() -> "Address is required"
                                phoneNumber.isBlank() -> "Phone number is required"
                                emailAddress.isBlank() -> "Email address is required"
                                parsedCashback == null -> "Please enter a valid cashback rate"
                                parsedCashback < BigDecimal.ZERO -> "Cashback rate cannot be negative"
                                parsedCashback > BigDecimal("100") -> "Cashback rate cannot exceed 100"
                                !monFriClosed && !isValidTimeOrder(monFriOpen, monFriClose) ->
                                    "Mon - Fri closing time must be after opening time"
                                !saturdayClosed && !isValidTimeOrder(saturdayOpen, saturdayClose) ->
                                    "Saturday closing time must be after opening time"
                                !sundayClosed && !isValidTimeOrder(sundayOpen, sundayClose) ->
                                    "Sunday closing time must be after opening time"
                                else -> null
                            }

                            if (localValidationMessage == null) {
                                onConfirm(
                                    address.trim(),
                                    buildOpeningHoursString(
                                        monFriClosed = monFriClosed,
                                        monFriOpen = monFriOpen,
                                        monFriClose = monFriClose,
                                        saturdayClosed = saturdayClosed,
                                        saturdayOpen = saturdayOpen,
                                        saturdayClose = saturdayClose,
                                        sundayClosed = sundayClosed,
                                        sundayOpen = sundayOpen,
                                        sundayClose = sundayClose
                                    ),
                                    cashbackRate.trim(),
                                    phoneNumber.trim(),
                                    emailAddress.trim()
                                )
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    pickerTarget?.let { target ->
        OakTimeInputDialog(
            initialHour = pickerHour,
            initialMinute = pickerMinute,
            onDismiss = { pickerTarget = null },
            onConfirm = { formatted ->
                when (target) {
                    TimePickerTarget.MonFriOpen -> monFriOpen = formatted
                    TimePickerTarget.MonFriClose -> monFriClose = formatted
                    TimePickerTarget.SaturdayOpen -> saturdayOpen = formatted
                    TimePickerTarget.SaturdayClose -> saturdayClose = formatted
                    TimePickerTarget.SundayOpen -> sundayOpen = formatted
                    TimePickerTarget.SundayClose -> sundayClose = formatted
                }
                localValidationMessage = null
                pickerTarget = null
            }
        )
    }
}

private enum class TimePickerTarget {
    MonFriOpen,
    MonFriClose,
    SaturdayOpen,
    SaturdayClose,
    SundayOpen,
    SundayClose
}

@Composable
fun OpeningHoursPickerRow(
    label: String,
    isClosed: Boolean,
    onClosedChange: (Boolean) -> Unit,
    openTime: String,
    closeTime: String,
    onOpenTimeClick: () -> Unit,
    onCloseTimeClick: () -> Unit
) {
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
                    onClick = onOpenTimeClick
                )

                TimePickerCard(
                    label = "Closes",
                    time = closeTime,
                    modifier = Modifier.weight(1f),
                    onClick = onCloseTimeClick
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
        border = androidx.compose.foundation.BorderStroke(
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

@SuppressLint("DefaultLocale")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OakTimeInputDialog(
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val timeState = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = true
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                TitleText(
                    text = "Select Time",
                    color = OakOrange
                )

                Spacer(modifier = Modifier.height(6.dp))

                SubtitleText(
                    text = "Enter a time for this schedule",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(18.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.22f),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        CompositionLocalProvider(
                            LocalTextStyle provides MaterialTheme.typography.bodyLarge
                        ) {
                            TimeInput(
                                state = timeState,
                                colors = TimePickerDefaults.colors(
                                    clockDialColor = Color.White,
                                    selectorColor = OakOrange,
                                    containerColor = Color.White,
                                    periodSelectorSelectedContainerColor = OakOrange,
                                    periodSelectorUnselectedContainerColor = Color.White,
                                    timeSelectorSelectedContainerColor = OakOrange,
                                    timeSelectorUnselectedContainerColor = Color.White,
                                    timeSelectorSelectedContentColor = Color.White,
                                    timeSelectorUnselectedContentColor = MaterialTheme.colorScheme.onSurface
                                )
                            )
                        }                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SecondaryButton(
                        text = "Cancel",
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    )

                    PrimaryButton(
                        text = "Confirm",
                        onClick = {
                            onConfirm(
                                String.format(
                                    "%02d:%02d",
                                    timeState.hour,
                                    timeState.minute
                                )
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

private data class DayHours(
    val isClosed: Boolean,
    val openTime: String,
    val closeTime: String
)

private data class ParsedOpeningHours(
    val monFri: DayHours,
    val saturday: DayHours,
    val sunday: DayHours
)

private fun parseOpeningHoursStructured(value: String): ParsedOpeningHours {
    var monFri = DayHours(isClosed = false, openTime = "06:00", closeTime = "17:00")
    var saturday = DayHours(isClosed = false, openTime = "07:00", closeTime = "17:00")
    var sunday = DayHours(isClosed = false, openTime = "08:00", closeTime = "14:00")

    value.split(",").map { it.trim() }.forEach { part ->
        when {
            part.startsWith("Mon-Fri", ignoreCase = true) -> {
                monFri = parseSingleDayHours(part.removePrefix("Mon-Fri").trim())
            }

            part.startsWith("Sat", ignoreCase = true) -> {
                saturday = parseSingleDayHours(part.removePrefix("Sat").trim())
            }

            part.startsWith("Sun", ignoreCase = true) -> {
                sunday = parseSingleDayHours(part.removePrefix("Sun").trim())
            }
        }
    }

    return ParsedOpeningHours(
        monFri = monFri,
        saturday = saturday,
        sunday = sunday
    )
}

private fun parseSingleDayHours(raw: String): DayHours {
    val cleaned = raw.removePrefix(":").trim()

    if (cleaned.equals("Closed", ignoreCase = true)) {
        return DayHours(
            isClosed = true,
            openTime = "09:00",
            closeTime = "17:00"
        )
    }

    val parts = cleaned.split("-").map { it.trim() }
    return if (parts.size == 2) {
        DayHours(
            isClosed = false,
            openTime = parts[0],
            closeTime = parts[1]
        )
    } else {
        DayHours(
            isClosed = false,
            openTime = "09:00",
            closeTime = "17:00"
        )
    }
}

private fun buildOpeningHoursString(
    monFriClosed: Boolean,
    monFriOpen: String,
    monFriClose: String,
    saturdayClosed: Boolean,
    saturdayOpen: String,
    saturdayClose: String,
    sundayClosed: Boolean,
    sundayOpen: String,
    sundayClose: String
): String {
    val monFriPart = if (monFriClosed) {
        "Mon-Fri Closed"
    } else {
        "Mon-Fri ${normalizeHours(monFriOpen)}-${normalizeHours(monFriClose)}"
    }

    val saturdayPart = if (saturdayClosed) {
        "Sat Closed"
    } else {
        "Sat ${normalizeHours(saturdayOpen)}-${normalizeHours(saturdayClose)}"
    }

    val sundayPart = if (sundayClosed) {
        "Sun Closed"
    } else {
        "Sun ${normalizeHours(sundayOpen)}-${normalizeHours(sundayClose)}"
    }

    return "$monFriPart, $saturdayPart, $sundayPart"
}

private fun normalizeHours(value: String): String {
    return value.trim().replace(" ", "")
}

@RequiresApi(Build.VERSION_CODES.O)
private fun isValidTimeOrder(openTime: String, closeTime: String): Boolean {
    val open = LocalTime.parse(openTime)
    val close = LocalTime.parse(closeTime)
    return close.isAfter(open)
}
