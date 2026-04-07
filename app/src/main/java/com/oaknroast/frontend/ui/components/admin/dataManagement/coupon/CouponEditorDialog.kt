package com.oaknroast.frontend.ui.components.admin.dataManagement.coupon


import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import com.oaknroast.frontend.ui.components.EnumSelectionField
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TextField
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OakOrange

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.height
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import java.time.Instant
import java.time.ZoneId

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun CouponEditorDialog(
    title: String,
    confirmText: String,
    initialName: String,
    initialDescription: String,
    initialType: String,
    initialRedemptionDescription: String,
    initialValid: Boolean,
    initialExpiryDate: String,
    availableTypes: List<String>,
    isSaving: Boolean,
    errorMessage: String? = null,
    showValidityToggle: Boolean = true,
    onDismiss: () -> Unit,
    onConfirm: (
        name: String,
        description: String,
        type: String,
        redemptionDescription: String,
        valid: Boolean,
        expiryDate: String
    ) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var description by remember { mutableStateOf(initialDescription) }
    var type by remember { mutableStateOf(initialType) }
    var redemptionDescription by remember { mutableStateOf(initialRedemptionDescription) }
    var valid by remember { mutableStateOf(initialValid) }
    var expiryDate by remember { mutableStateOf(initialExpiryDate) }
    var localValidationMessage by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp),
            shape = RoundedCornerShape(28.dp),
            color = Color.White,
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        TitleText(text = title)
                        Spacer(modifier = Modifier.height(4.dp))
                        SubtitleText(
                            text = if (title.contains("Edit", ignoreCase = true)) {
                                "Update coupon details"
                            } else {
                                "Create a new coupon"
                            }
                        )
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

                ModernCouponSectionCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        TextField(
                            value = name,
                            onValueChange = {
                                name = it
                                localValidationMessage = null
                            },
                            label = "Coupon Name",
                            modifier = Modifier.fillMaxWidth()
                        )

                        TextField(
                            value = description,
                            onValueChange = {
                                description = it
                                localValidationMessage = null
                            },
                            label = "Description",
                            modifier = Modifier.fillMaxWidth()
                        )

                        EnumSelectionField(
                            label = "Type",
                            selectedValue = type,
                            options = availableTypes,
                            onValueSelected = {
                                type = it
                                localValidationMessage = null
                            }
                        )

                        TextField(
                            value = redemptionDescription,
                            onValueChange = {
                                redemptionDescription = it
                                localValidationMessage = null
                            },
                            label = "Redemption Description",
                            modifier = Modifier.fillMaxWidth()
                        )

                        Column {
                            SubtitleText(text = "Expiry Date")
                            Spacer(modifier = Modifier.height(6.dp))

                            SecondaryButton(
                                text = if (expiryDate.isBlank()) "Select Expiry Date" else expiryDate,
                                onClick = { showDatePicker = true },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                if (showValidityToggle) {
                    Spacer(modifier = Modifier.height(14.dp))

                    ModernCouponSectionCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                SubtitleText(text = "Coupon Validity")
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (valid) "This coupon is valid" else "This coupon is invalid",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Switch(
                                checked = valid,
                                onCheckedChange = { valid = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    uncheckedThumbColor = Color.White,
                                    checkedTrackColor = OakOrange,
                                    uncheckedTrackColor = Color(0xFFBDBDBD),
                                    checkedBorderColor = Color.Transparent,
                                    uncheckedBorderColor = Color.Transparent
                                )
                            )
                        }
                    }
                }

                val combinedError = localValidationMessage ?: errorMessage
                if (!combinedError.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = combinedError,
                        color = Color(0xFFC62828),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFFFEBEE), RoundedCornerShape(12.dp))
                            .padding(12.dp)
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
                            localValidationMessage = when {
                                name.isBlank() -> "Name is required"
                                type.isBlank() -> "Please select a type"
                                redemptionDescription.isBlank() -> "Redemption description is required"
                                else -> null
                            }

                            if (localValidationMessage == null) {
                                onConfirm(
                                    name.trim(),
                                    description.trim(),
                                    type,
                                    redemptionDescription.trim(),
                                    valid,
                                    expiryDate.trim()
                                )
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                PrimaryButton(
                    text = "Select",
                    onClick = {
                        val millis = datePickerState.selectedDateMillis
                        if (millis != null) {
                            val localDate = Instant.ofEpochMilli(millis)
                                .atZone(ZoneId.systemDefault())
                                .toLocalDate()
                            expiryDate = localDate.toString()
                        }
                        showDatePicker = false
                    }
                )
            },
            dismissButton = {
                SecondaryButton(
                    text = "Cancel",
                    onClick = { showDatePicker = false }
                )
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}


@Composable
private fun ModernCouponSectionCard(
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        shadowElevation = 4.dp,
        border = BorderStroke(1.dp, OakOrange.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            content = content
        )
    }
}