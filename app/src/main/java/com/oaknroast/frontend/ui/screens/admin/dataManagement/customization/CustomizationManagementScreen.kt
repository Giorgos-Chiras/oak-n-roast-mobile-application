package com.oaknroast.frontend.ui.screens.admin.dataManagement.customization

import OakHeader
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.oaknroast.frontend.model.CustomizationDTOs.CustomizationDTO
import com.oaknroast.frontend.model.CustomizationType
import com.oaknroast.frontend.repository.CustomizationRepository
import com.oaknroast.frontend.ui.components.admin.SuccessDialog
import com.oaknroast.frontend.ui.components.admin.dataManagement.customization.CustomizationEditorDialog
import com.oaknroast.frontend.ui.components.admin.dataManagement.customization.CustomizationManagementCard
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TextField
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.viewmodel.customization.CustomizationsManagementViewModel
import com.oaknroast.frontend.viewmodel.customization.CustomizationsManagementViewModelFactory

@Composable
fun CustomizationsManagementScreen(
    repository: CustomizationRepository,
    onBackClick: (() -> Unit)? = null
) {
    val viewModel: CustomizationsManagementViewModel = viewModel(
        factory = CustomizationsManagementViewModelFactory(repository)
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var showCreateDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<CustomizationDTO?>(null) }
    var deletingItem by remember { mutableStateOf<CustomizationDTO?>(null) }

    var showSuccessDialog by remember { mutableStateOf(false) }
    var successDialogTitle by remember { mutableStateOf("") }
    var successDialogMessage by remember { mutableStateOf("") }

    val filteredItems = uiState.items.filter { item ->
        val query = uiState.searchQuery.trim().lowercase()
        if (query.isBlank()) {
            true
        } else {
            item.name.lowercase().contains(query) ||
                    item.type.lowercase().contains(query)
        }
    }

    OakHeader(onBackClick = onBackClick)

    Column(
        modifier = Modifier.fillMaxSize()
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            TitleText(text = "Customization Management")
            Spacer(modifier = Modifier.height(8.dp))
            SubtitleText(text = "Create, edit, and manage customizations")

            Spacer(modifier = Modifier.height(20.dp))

            TextField(
                value = uiState.searchQuery,
                onValueChange = viewModel::updateSearchQuery,
                label = "Search customizations",
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PrimaryButton(
                    text = "Add Customization",
                    onClick = {
                        viewModel.clearMessages()
                        showCreateDialog = true
                    },
                    modifier = Modifier.weight(1f)
                )

                SecondaryButton(
                    text = "Refresh",
                    onClick = { viewModel.loadCustomizations() },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            uiState.errorMessage?.let {
                Text(
                    text = it,
                    color = Color(0xFFC62828),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFFEBEE), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                filteredItems.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 24.dp),
                        contentAlignment = Alignment.TopStart
                    ) {
                        SubtitleText(text = "No customizations found")
                    }
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = filteredItems,
                            key = { it.id!! }
                        ) { item ->
                            CustomizationManagementCard(
                                item = item,
                                onEditClick = {
                                    viewModel.clearMessages()
                                    editingItem = item
                                },
                                onDeleteClick = {
                                    viewModel.clearMessages()
                                    deletingItem = item
                                },
                                onToggleActiveClick = {
                                    viewModel.toggleActiveStatus(item.id)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CustomizationEditorDialog(
            title = "Create Customization",
            confirmText = "Create",
            initialName = "",
            initialPrice = "",
            initialType = "",
            availableTypes = CustomizationType.entries.map { it.name },
            isSaving = uiState.isSaving,
            errorMessage = uiState.errorMessage,
            onDismiss = { showCreateDialog = false },
            onConfirm = { name, price, type ->
                viewModel.createCustomization(
                    name = name,
                    price = price,
                    type = type
                )
            }
        )
    }

    editingItem?.let { item ->
        CustomizationEditorDialog(
            title = "Edit Customization",
            confirmText = "Save",
            initialName = item.name,
            initialPrice = item.price.toString(),
            initialType = item.type,
            availableTypes = CustomizationType.entries.map { it.name },
            isSaving = uiState.isSaving,
            errorMessage = uiState.errorMessage,
            onDismiss = { editingItem = null },
            onConfirm = { name, price, type ->
                viewModel.updateCustomization(
                    original = item,
                    name = name,
                    price = price,
                    type = type
                )
            }
        )
    }

    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let { message ->
            showCreateDialog = false
            editingItem = null

            successDialogTitle = when {
                message.contains("created", ignoreCase = true) -> "Customization Created"
                message.contains("updated", ignoreCase = true) -> "Customization Updated"
                message.contains("deleted", ignoreCase = true) -> "Customization Deleted"
                else -> "Success"
            }

            successDialogMessage = message
            showSuccessDialog = true
        }
    }

    if (showSuccessDialog) {
        SuccessDialog(
            title = successDialogTitle,
            message = successDialogMessage,
            onDismiss = {
                showSuccessDialog = false
                viewModel.clearMessages()
            }
        )
    }

    deletingItem?.let { item ->
        AlertDialog(
            onDismissRequest = { deletingItem = null },
            containerColor = Color.White,
            title = { Text("Delete Customization") },
            text = {
                Text("Are you sure you want to delete ${item.name}?")
            },
            confirmButton = {
                PrimaryButton(
                    text = "Delete",
                    onClick = {
                        viewModel.deleteCustomization(item.id)
                        deletingItem = null
                    }
                )
            },
            dismissButton = {
                SecondaryButton(
                    text = "Cancel",
                    onClick = { deletingItem = null }
                )
            }
        )
    }
}