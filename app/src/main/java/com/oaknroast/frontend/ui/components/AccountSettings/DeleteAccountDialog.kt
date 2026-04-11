package com.oaknroast.frontend.ui.components.AccountSettings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TextField
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.TextPrimary

@Composable
fun DeleteAccountDialog(
    isDeleting: Boolean,
    onDismiss: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    val confirmationPhrase = "DELETE MY ACCOUNT"
    var input by remember { mutableStateOf("") }

    val matchesConfirmation = input.trim() == confirmationPhrase

    AlertDialog(
        onDismissRequest = { if (!isDeleting) onDismiss() },
        containerColor = MaterialTheme.colorScheme.background,
        title = {
            TitleText(
                text = "Delete Account",
                color = Color(0xFFD32F2F)
            )
        },
        text = {
            Column {
                SubtitleText(
                    text = "Are you sure you want to delete your account?",
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(12.dp))

                BodyText(
                    text = "Your account will be disabled immediately and permanently deleted after 14 days."
                )

                Spacer(modifier = Modifier.height(8.dp))

                BodyText(
                    text = "To prevent accidental deletion, type the confirmation text below."
                )

                Spacer(modifier = Modifier.height(16.dp))

                SubtitleText(
                    text = confirmationPhrase,
                    color = Color(0xFFD32F2F)
                )

                Spacer(modifier = Modifier.height(12.dp))

                TextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = "Type confirmation here"
                )
            }
        },
        confirmButton = {
            PrimaryButton(
                text = if (isDeleting) "Deleting..." else "Delete",
                onClick = onConfirmDelete,
                enabled = matchesConfirmation && !isDeleting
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