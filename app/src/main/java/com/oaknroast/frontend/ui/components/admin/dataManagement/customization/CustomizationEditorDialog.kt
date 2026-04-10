package com.oaknroast.frontend.ui.components.admin.dataManagement.customization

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
import com.oaknroast.frontend.ui.components.text.NumberTextField
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TextField
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OakOrange

@Composable
fun CustomizationEditorDialog(
    title: String,
    confirmText: String,
    initialName: String,
    initialPrice: String,
    initialType: String,
    availableTypes: List<String>,
    isSaving: Boolean,
    errorMessage: String? = null,
    onDismiss: () -> Unit,
    onConfirm: (
        name: String,
        price: String,
        type: String
    ) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var price by remember { mutableStateOf(initialPrice) }
    var type by remember { mutableStateOf(initialType) }
    var localValidationMessage by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp),
            shape = RoundedCornerShape(28.dp),
            color = Color.White,
            tonalElevation = 0.dp,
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
                                "Update customization details"
                            } else {
                                "Add a new customization"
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

                ModernCustomizationSectionCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        TextField(
                            value = name,
                            onValueChange = {
                                name = it
                                localValidationMessage = null
                            },
                            label = "Customization Name",
                            modifier = Modifier.fillMaxWidth()
                        )

                        NumberTextField(
                            value = price,
                            onValueChange = {
                                price = it
                                localValidationMessage = null
                            },
                            label = "Price",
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
                            val parsedPrice = price.toDoubleOrNull()

                            localValidationMessage = when {
                                name.isBlank() -> "Name is required"
                                parsedPrice == null -> "Please enter a valid price"
                                type.isBlank() -> "Please select a type"
                                else -> null
                            }

                            if (localValidationMessage == null) {
                                onConfirm(
                                    name.trim(),
                                    price.trim(),
                                    type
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

@Composable
private fun ModernCustomizationSectionCard(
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