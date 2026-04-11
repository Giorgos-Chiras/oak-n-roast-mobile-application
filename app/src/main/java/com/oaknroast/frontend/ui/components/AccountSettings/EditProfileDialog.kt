package com.oaknroast.frontend.ui.components.AccountSettings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.model.UserDTOs.UserResponse
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TextField
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.TextSecondary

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
        onDismissRequest = { if (!isSaving) onDismiss() },
        containerColor = MaterialTheme.colorScheme.background,
        shape = RoundedCornerShape(28.dp),

        title = {
            TitleText(text = "Edit Profile")
        },

        text = {
            Column {

                SubtitleText(
                    text = "Update your personal details",
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(20.dp))

                Column {

                    TextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = "Username",
                        placeholder = "Enter your name",
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Column {
                    TextField(
                        value = email,
                        onValueChange = { email = it },
                        label = "Email",
                        placeholder = "Enter your email",
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Column {
                    TextField(
                        value = displayPhone,
                        onValueChange = {},
                        label = "Phone Number",
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

            }
        },

        confirmButton = {
            PrimaryButton(
                text = if (isSaving) "Saving..." else "Save Changes",
                onClick = { onSave(fullName.trim(), email.trim()) },
                enabled = isValid && !isSaving,
                modifier = Modifier.fillMaxWidth()
            )
        },

        dismissButton = {
            SecondaryButton(
                text = "Cancel",
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            )
        }
    )
}