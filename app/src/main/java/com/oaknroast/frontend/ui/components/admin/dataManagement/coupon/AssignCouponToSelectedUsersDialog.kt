package com.oaknroast.frontend.ui.components.admin.dataManagement.coupon


import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TextField


@Composable
fun AssignCouponToSelectedUsersDialog(
    couponName: String,
    users: List<Pair<Long, String>>,
    isSaving: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onAssign: (List<Long>) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val selectedUsers = remember { mutableStateListOf<Long>() }

    val filteredUsers = users.filter { (_, displayText) ->
        val query = searchQuery.trim().lowercase()
        query.isBlank() || displayText.lowercase().contains(query)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = { Text("Assign to Selected Customers") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SubtitleText(text = couponName)

                TextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = "Search by name or phone",
                    modifier = Modifier.fillMaxWidth()
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                ) {
                    items(
                        items = filteredUsers,
                        key = { it.first }
                    ) { user ->
                        val userId = user.first
                        val display = user.second
                        val isSelected = selectedUsers.contains(userId)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (isSelected) {
                                        selectedUsers.remove(userId)
                                    } else {
                                        selectedUsers.add(userId)
                                    }
                                }
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isSelected,
                                onCheckedChange = {
                                    if (isSelected) {
                                        selectedUsers.remove(userId)
                                    } else {
                                        selectedUsers.add(userId)
                                    }
                                }
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = display,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                errorMessage?.let {
                    Text(
                        text = it,
                        color = Color(0xFFC62828),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        },
        confirmButton = {
            PrimaryButton(
                text = if (isSaving) "Assigning..." else "Assign Selected",
                onClick = { onAssign(selectedUsers.toList()) }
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