package com.oaknroast.frontend.ui.components.newsFeed

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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

// Redundant
@Composable
fun DeleteNewsPostDialog(
    isDeleting: Boolean,
    onDismiss: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    val confirmationPhrase = "DELETE"
    var input by remember { mutableStateOf("") }
    val matches = input.trim() == confirmationPhrase

    AlertDialog(
        onDismissRequest = { if (!isDeleting) onDismiss() },
        containerColor = MaterialTheme.colorScheme.background,
        title = {
            TitleText(
                text = "Delete News Post",
                color = Color(0xFFD32F2F)
            )
        },
        text = {
            Column {
                SubtitleText(
                    text = "Are you sure you want to delete this post?",
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))
                BodyText(text = "This action cannot be undone.")
                Spacer(modifier = Modifier.height(16.dp))
                SubtitleText(text = confirmationPhrase, color = Color(0xFFD32F2F))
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
                enabled = matches && !isDeleting
            )
        },
        dismissButton = {
            SecondaryButton(text = "Cancel", onClick = onDismiss)
        }
    )
}