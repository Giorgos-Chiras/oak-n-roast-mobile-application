package com.oaknroast.frontend.ui.components.newsFeed

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.ui.theme.TextPrimary

// Redundant
@Composable
fun DeleteNewsPostDialog(
    isDeleting: Boolean,
    onDismiss: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    AlertDialog(
        onDismissRequest = {
            if (!isDeleting) onDismiss()
        },
        containerColor = MaterialTheme.colorScheme.background,
        shape = RoundedCornerShape(20.dp),
        title = {
            TitleText(
                text = "Delete Post",
                color = OakOrange
            )
        },
        text = {
            SubtitleText(
                text = "Are you sure you want to delete this post?",
                color = TextPrimary
            )
        },
        confirmButton = {
            PrimaryButton(
                text = if (isDeleting) "Deleting..." else "Delete",
                containerColor = Color.Red,
                onClick = onConfirmDelete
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