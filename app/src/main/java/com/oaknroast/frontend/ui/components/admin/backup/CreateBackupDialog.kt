package com.oaknroast.frontend.ui.components.admin.backup

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.Background


@Composable
fun CreateBackupDialog(
    isCreating: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = {
            if (!isCreating) onDismiss()
        },
        containerColor = Background,
        shape = RoundedCornerShape(20.dp),

        title = {
            TitleText(text = "Create Backup")
        },

        text = {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                SubtitleText(
                    text = "This will create a full snapshot of your database that you can restore later.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )


                errorMessage?.let {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        },

        confirmButton = {
            PrimaryButton(
                text = if (isCreating) "Creating..." else "Create Backup",
                onClick = onConfirm,
                enabled = !isCreating
            )
        },

        dismissButton = {
            SecondaryButton(
                text = "Cancel",
                onClick = onDismiss,
                enabled = !isCreating
            )
        }
    )
}