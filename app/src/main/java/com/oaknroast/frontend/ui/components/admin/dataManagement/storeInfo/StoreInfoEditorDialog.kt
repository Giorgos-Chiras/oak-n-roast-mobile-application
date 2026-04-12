package com.oaknroast.frontend.ui.components.admin.dataManagement.storeInfo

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
import com.oaknroast.frontend.ui.components.ModernSectionCard
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.text.NumberTextField
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TextField
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OakOrange


@Composable
fun StoreInfoEditorDialog(
    title: String,
    confirmText: String,
    initialAddress: String,
    initialOpeningHours: String,
    initialCashbackRate: String,
    isSaving: Boolean,
    errorMessage: String? = null,
    onDismiss: () -> Unit,
    onConfirm: (
        address: String,
        openingHours: String,
        cashbackRate: String
    ) -> Unit
) {
    var address by remember { mutableStateOf(initialAddress) }
    var cashbackRate by remember { mutableStateOf(initialCashbackRate) }

    var monFriHours by remember { mutableStateOf("") }
    var saturdayHours by remember { mutableStateOf("") }
    var sundayHours by remember { mutableStateOf("") }

    var localValidationMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(initialAddress, initialOpeningHours, initialCashbackRate) {
        address = initialAddress
        cashbackRate = initialCashbackRate

        val parsed = parseOpeningHours(initialOpeningHours)
        monFriHours = parsed.monFri
        saturdayHours = parsed.saturday
        sundayHours = parsed.sunday
    }

    Dialog(onDismissRequest = onDismiss) {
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
                        SubtitleText(text = "Update store address, hours, and cashback")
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
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        TitleText(text = "Opening Hours")
                        SubtitleText(text = "Set the hours for each group of days")

                        TextField(
                            value = monFriHours,
                            onValueChange = {
                                monFriHours = it
                                localValidationMessage = null
                            },
                            label = "Mon - Fri",
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = "Opening Hours"
                        )

                        TextField(
                            value = saturdayHours,
                            onValueChange = {
                                saturdayHours = it
                                localValidationMessage = null
                            },
                            label = "Saturday",
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = "Opening Hours"
                        )

                        TextField(
                            value = sundayHours,
                            onValueChange = {
                                sundayHours = it
                                localValidationMessage = null
                            },
                            label = "Sunday",
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = "Opening Hours"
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
                                monFriHours.isBlank() -> "Mon - Fri hours are required"
                                saturdayHours.isBlank() -> "Saturday hours are required"
                                sundayHours.isBlank() -> "Sunday hours are required"
                                !isValidHoursRange(monFriHours) -> "Mon - Fri hours must be like 06:00-18:00"
                                !isValidHoursRange(saturdayHours) -> "Saturday hours must be like 07:00-18:00"
                                !isValidHoursRange(sundayHours) -> "Sunday hours must be like 08:00-14:00"
                                parsedCashback == null -> "Please enter a valid cashback rate"
                                parsedCashback < java.math.BigDecimal.ZERO -> "Cashback rate cannot be negative"
                                parsedCashback > java.math.BigDecimal("100") -> "Cashback rate cannot exceed 100"
                                else -> null
                            }

                            if (localValidationMessage == null) {
                                val formattedOpeningHours =
                                    "Mon-Fri ${normalizeHours(monFriHours)}, Sat ${normalizeHours(saturdayHours)}, Sun ${normalizeHours(sundayHours)}"

                                onConfirm(
                                    address.trim(),
                                    formattedOpeningHours,
                                    cashbackRate.trim()
                                )
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

private data class ParsedOpeningHours(
    val monFri: String,
    val saturday: String,
    val sunday: String
)

private fun parseOpeningHours(value: String): ParsedOpeningHours {
    var monFri = ""
    var saturday = ""
    var sunday = ""

    value.split(",").map { it.trim() }.forEach { part ->
        when {
            part.startsWith("Mon-Fri", ignoreCase = true) -> {
                monFri = part.removePrefix("Mon-Fri").trim().removePrefix(":").trim()
            }
            part.startsWith("Sat", ignoreCase = true) -> {
                saturday = part.removePrefix("Sat").trim().removePrefix(":").trim()
            }
            part.startsWith("Sun", ignoreCase = true) -> {
                sunday = part.removePrefix("Sun").trim().removePrefix(":").trim()
            }
        }
    }

    return ParsedOpeningHours(
        monFri = monFri,
        saturday = saturday,
        sunday = sunday
    )
}

private fun isValidHoursRange(value: String): Boolean {
    val normalized = value.trim()
    val regex = Regex("""^\d{2}:\d{2}\s*-\s*\d{2}:\d{2}$""")
    return regex.matches(normalized)
}

private fun normalizeHours(value: String): String {
    return value.trim().replace(" ", "")
}