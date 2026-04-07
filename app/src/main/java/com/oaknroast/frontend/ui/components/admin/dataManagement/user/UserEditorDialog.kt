package com.oaknroast.frontend.ui.components.admin.dataManagement.user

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

@Composable
fun UserEditorDialog(
    title: String,
    confirmText: String,
    initialFullName: String,
    initialEmail: String,
    initialRole: String,
    initialStatus: String,
    availableRoles: List<String>,
    availableStatuses: List<String>,
    isSaving: Boolean,
    errorMessage: String? = null,
    onDismiss: () -> Unit,
    onConfirm: (fullName: String, email: String, role: String, status: String) -> Unit
) {
    var fullName by remember { mutableStateOf(initialFullName) }
    var email by remember { mutableStateOf(initialEmail) }
    var role by remember { mutableStateOf(initialRole) }
    var status by remember { mutableStateOf(initialStatus) }
    var localValidationMessage by remember { mutableStateOf<String?>(null) }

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
                        SubtitleText(text = "Update user details")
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

                ModernUserSectionCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        TextField(
                            value = fullName,
                            onValueChange = {
                                fullName = it
                                localValidationMessage = null
                            },
                            label = "Full Name",
                            modifier = Modifier.fillMaxWidth()
                        )

                        TextField(
                            value = email,
                            onValueChange = {
                                email = it
                                localValidationMessage = null
                            },
                            label = "Email",
                            modifier = Modifier.fillMaxWidth()
                        )

                        EnumSelectionField(
                            label = "Role",
                            selectedValue = role,
                            options = availableRoles,
                            onValueSelected = {
                                role = it
                                localValidationMessage = null
                            }
                        )

                        EnumSelectionField(
                            label = "Status",
                            selectedValue = status,
                            options = availableStatuses,
                            onValueSelected = {
                                status = it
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
                            localValidationMessage = when {
                                fullName.isBlank() -> "Full name is required"
                                email.isBlank() -> "Email is required"
                                role.isBlank() -> "Role is required"
                                status.isBlank() -> "Status is required"
                                else -> null
                            }

                            if (localValidationMessage == null) {
                                onConfirm(
                                    fullName.trim(),
                                    email.trim(),
                                    role,
                                    status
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
private fun ModernUserSectionCard(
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