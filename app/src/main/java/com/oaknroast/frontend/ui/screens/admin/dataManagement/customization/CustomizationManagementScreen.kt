package com.oaknroast.frontend.ui.screens.admin.dataManagement.customization

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.oaknroast.frontend.BackHandler.HandleBackPress
import com.oaknroast.frontend.model.CustomizationDTOs.CustomizationDTO
import com.oaknroast.frontend.model.CustomizationType
import com.oaknroast.frontend.repository.CustomizationRepository
import com.oaknroast.frontend.ui.components.admin.SuccessDialog
import com.oaknroast.frontend.ui.components.admin.dataManagement.customization.CustomizationEditorDialog
import com.oaknroast.frontend.ui.components.admin.dataManagement.customization.CustomizationManagementCard
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.menu.CategoryFilterBar
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TextField
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.viewmodel.customization.CustomizationsManagementViewModel
import com.oaknroast.frontend.viewmodel.customization.CustomizationsManagementViewModelFactory

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@Composable
fun CustomizationsManagementScreen(
    repository: CustomizationRepository,
    onBackClick: (() -> Unit)? = null
) {
    val viewModel: CustomizationsManagementViewModel = viewModel(
        factory = CustomizationsManagementViewModelFactory(repository)
    )

    HandleBackPress(
        onBack = onBackClick
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var showCreateDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<CustomizationDTO?>(null) }
    var deletingItem by remember { mutableStateOf<CustomizationDTO?>(null) }

    var showSuccessDialog by remember { mutableStateOf(false) }
    var successDialogTitle by remember { mutableStateOf("") }
    var successDialogMessage by remember { mutableStateOf("") }

    var selectedType by remember { mutableStateOf("ALL") }
    var isRefreshing by remember { mutableStateOf(false) }

    val types = remember {
        buildList {
            add("ALL")
            addAll(CustomizationType.entries.map { it.name })
        }
    }

    val filteredItems = uiState.items.filter { item ->
        val query = uiState.searchQuery.trim().lowercase()

        val matchesSearch = if (query.isBlank()) {
            true
        } else {
            item.name.lowercase().contains(query) ||
                    item.type.lowercase().contains(query)
        }

        val matchesType = selectedType == "ALL" ||
                item.type.equals(selectedType, ignoreCase = true)

        matchesSearch && matchesType
    }

    val pullRefreshState = rememberPullRefreshState(
        refreshing = isRefreshing,
        onRefresh = {
            isRefreshing = true
            viewModel.loadCustomizations()
        }
    )

    LaunchedEffect(uiState.isLoading) {
        if (!uiState.isLoading) {
            isRefreshing = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pullRefresh(pullRefreshState)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            TitleText(
                text = "Customization Management",
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
            )

            CategoryFilterBar(
                categories = types,
                selectedCategory = selectedType,
                onCategorySelected = { selectedType = it }
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Spacer(modifier = Modifier.height(8.dp))

                TextField(
                    value = uiState.searchQuery,
                    onValueChange = viewModel::updateSearchQuery,
                    label = "Search customizations",
                    modifier = Modifier.fillMaxWidth()
                )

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
                    uiState.isLoading && !isRefreshing && filteredItems.isEmpty() -> {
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
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 96.dp)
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

        PullRefreshIndicator(
            refreshing = isRefreshing,
            state = pullRefreshState,
            modifier = Modifier.align(Alignment.TopCenter),
            contentColor = OakOrange
        )

        Surface(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .size(64.dp),
            shape = CircleShape,
            color = OakOrange,
            shadowElevation = 8.dp,
            onClick = {
                viewModel.clearMessages()
                showCreateDialog = true
            }
        ) {
            Box(
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add customization",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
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