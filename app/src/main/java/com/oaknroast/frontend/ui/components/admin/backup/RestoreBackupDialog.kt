package com.oaknroast.frontend.ui.components.admin.backup


import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.model.BackupDTOs.BackupResponseDTO
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.Background

@RequiresApi(Build.VERSION_CODES.O)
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
        containerColor = Background,
        shape = RoundedCornerShape(20.dp),

        title = {
            TitleText(text = "Restore Backup")
        },

        text = {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                SubtitleText(
                    text = "You are about to restore the following backup:",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp)
                    ) {
                        SubtitleText(
                            text = formatEnum(backup.type),
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        SubtitleText(
                            text = formatBackupDate(backup.createdAt),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "This will replace the current database state.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        },

        confirmButton = {
            PrimaryButton(
                text = if (isRestoring) "Restoring..." else "Restore",
                onClick = onConfirm,
                enabled = !isRestoring
            )
        },

        dismissButton = {
            SecondaryButton(
                text = "Cancel",
                onClick = onDismiss,
                enabled = !isRestoring
            )
        }
    )
}