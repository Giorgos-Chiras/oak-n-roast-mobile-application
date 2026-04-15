package com.oaknroast.frontend.ui.components.admin.backup


import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.oaknroast.frontend.model.BackupDTOs.BackupResponseDTO

@Composable
fun RestoreBackupDialog(
    backup: BackupResponseDTO,
    isRestoring: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = {
            if (!isRestoring) onDismiss()
        },
        title = {
            Text("Restore Backup")
        },
        text = {
            Text(
                "Are you sure you want to restore backup \"${backup.fileName}\"? This will replace the current database state."
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                enabled = !isRestoring
            ) {
                Text(if (isRestoring) "Restoring..." else "Restore")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isRestoring
            ) {
                Text("Cancel")
            }
        }
    )
}