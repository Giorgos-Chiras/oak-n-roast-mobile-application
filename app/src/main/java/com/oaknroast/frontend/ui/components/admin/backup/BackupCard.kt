package com.oaknroast.frontend.ui.components.admin.backup


import android.annotation.SuppressLint
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.model.BackupDTOs.BackupResponseDTO
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.theme.OakOrange

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun BackupCard(
    backup: BackupResponseDTO,
    onRestoreClick: () -> Unit
) {
    val isSuccess = backup.status.equals("SUCCESS", ignoreCase = true)
    val isFailed = backup.status.equals("FAILED", ignoreCase = true)

    val statusColor = when {
        isSuccess -> OakOrange
        isFailed -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.outline
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    SubtitleText(
                        text = formatEnum(backup.type),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    SubtitleText(
                        text = formatBackupDate(backup.createdAt),
                        color = MaterialTheme.colorScheme.surface
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = backup.fileName,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Black
                    )
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = statusColor.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = formatEnum(backup.status),
                        color = statusColor,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {

                backup.fileSizeBytes?.let {
                    SubtitleText(
                        text = "Size: ${formatBytes(it)}",
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                backup.checksumSha256?.let {
                    SubtitleText(
                        text = "Checksum: ${it.take(16)}...",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                backup.errorMessage?.takeIf { it.isNotBlank() }?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                SecondaryButton(
                    text = "Restore",
                    onClick = onRestoreClick,
                    enabled = isSuccess
                )
            }
        }
    }
}

@SuppressLint("DefaultLocale")
private fun formatBytes(bytes: Long): String {
    return when {
        bytes >= 1024 * 1024 * 1024 -> String.format("%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0))
        bytes >= 1024 * 1024 -> String.format("%.2f MB", bytes / (1024.0 * 1024.0))
        bytes >= 1024 -> String.format("%.2f KB", bytes / 1024.0)
        else -> "$bytes B"
    }
}

fun formatEnum(value: String): String {
    return value.lowercase().replaceFirstChar { it.uppercase() }
}


@RequiresApi(Build.VERSION_CODES.O)
fun formatBackupDate(raw: String): String {
    return try {
        java.time.LocalDateTime.parse(raw)
            .format(java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm"))
    } catch (_: Exception) {
        raw
    }
}