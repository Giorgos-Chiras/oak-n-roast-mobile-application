package com.oaknroast.frontend.ui.components.AccountSettings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.model.UserDTOs.UserResponse
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TextField
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.TextPrimary

@Composable
fun EditProfileDialog(
    user: UserResponse,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var fullName by remember(user.fullName) { mutableStateOf(user.fullName) }
    var email by remember(user.email) { mutableStateOf(user.email) }

    val displayPhone = remember(user.phoneNumber) {
        if (user.phoneNumber.startsWith("+357")) {
            user.phoneNumber.removePrefix("+357")
        } else {
            user.phoneNumber
        }
    }

    val isValid = fullName.trim().isNotBlank() && email.trim().isNotBlank()

    AlertDialog(
        onDismissRequest = {
            if (!isSaving) onDismiss()
        },
        containerColor = MaterialTheme.colorScheme.background,
        title = {
            TitleText(
                text = "Edit Details",
                color = TextPrimary
            )
        },
        text = {
            Column {
                BodyText(
                    text = "Update your account information below."
                )

                Spacer(modifier = Modifier.height(16.dp))

                TextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    placeholder = "Full name"
                )

                Spacer(modifier = Modifier.height(12.dp))

                TextField(
                    value = email,
                    onValueChange = { email = it },
                    placeholder = "Email"
                )

                Spacer(modifier = Modifier.height(12.dp))

                Column {
                    BodyText(text = "Phone Number")
                    Spacer(modifier = Modifier.height(4.dp))
                    SubtitleText(
                        text = displayPhone,
                        color = TextPrimary
                    )
                }
            }
        },
        confirmButton = {
            PrimaryButton(
                text = if (isSaving) "Saving..." else "Save",
                onClick = {
                    onSave(fullName.trim(), email.trim())
                },
                enabled = isValid && !isSaving
            )
        },
        dismissButton = {
            SecondaryButton(
                text = "Cancel",
                onClick = onDismiss
            )
        }
    )
}