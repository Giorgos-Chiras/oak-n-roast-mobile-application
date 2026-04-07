package com.oaknroast.frontend.ui.components.admin.dataManagement.user


import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.model.AccountStatus
import com.oaknroast.frontend.model.UserDTOs.UserResponse
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.theme.OakOrange

@Composable
fun UserManagementCard(
    user: UserResponse,
    onEditClick: () -> Unit,
    onDisableClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(
            containerColor = if (user.status == AccountStatus.ACTIVE.toString()) Color.White else Color(0xFFFAFAFA)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = user.fullName,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = user.email,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = user.phoneNumber,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                SubtitleText(text = user.role)
                Text(
                    text = if (user.status == AccountStatus.ACTIVE.toString()) "Active" else "Disabled",
                    color = if (user.status == AccountStatus.ACTIVE.toString()) OakOrange else Color(0xFF9E9E9E),
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Column {
                IconButton(onClick = onEditClick) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit user"
                    )
                }

                IconButton(
                    onClick = onDisableClick,
                    enabled = user.status == AccountStatus.ACTIVE.toString()
                ) {
                    Icon(
                        imageVector = Icons.Default.Block,
                        contentDescription = "Disable user",
                        tint = if (user.status == AccountStatus.ACTIVE.toString()) MaterialTheme.colorScheme.error else Color.Gray
                    )
                }
            }
        }
    }
}