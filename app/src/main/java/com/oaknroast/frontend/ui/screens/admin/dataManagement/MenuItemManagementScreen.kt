package com.oaknroast.frontend.ui.screens.admin.dataManagement

import OakHeader
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.oaknroast.frontend.BackHandler.HandleBackPress
import com.oaknroast.frontend.model.CustomizationType
import com.oaknroast.frontend.model.MenuItemCategory
import com.oaknroast.frontend.model.MenuItemDTOs.MenuItemDTO
import com.oaknroast.frontend.model.MenuItemTypes
import com.oaknroast.frontend.repository.MenuItemRepository
import com.oaknroast.frontend.ui.components.admin.dataManagement.menuItem.MenuItemEditorDialog
import com.oaknroast.frontend.ui.components.admin.dataManagement.menuItem.MenuItemManagementCard
import com.oaknroast.frontend.ui.components.admin.SuccessDialog
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.menu.CategoryFilterBar
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TextField
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.Background
import com.oaknroast.frontend.utils.uriToFile
import com.oaknroast.frontend.viewmodel.menuItems.MenuItemsManagementViewModel
import com.oaknroast.frontend.viewmodel.menuItems.MenuItemsManagementViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuItemsManagementScreen(
    repository: MenuItemRepository,
    onBackClick: () -> Unit
) {
    val viewModel: MenuItemsManagementViewModel = viewModel(
        factory = MenuItemsManagementViewModelFactory(repository)
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var showCreateDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<MenuItemDTO?>(null) }
    var deletingItem by remember { mutableStateOf<MenuItemDTO?>(null) }

    var showSuccessDialog by remember { mutableStateOf(false) }
    var successDialogTitle by remember { mutableStateOf("") }
    var successDialogMessage by remember { mutableStateOf("") }

    var selectedCategory by remember { mutableStateOf("ALL") }

    val categories = remember(uiState.items) {
        buildList {
            add("ALL")
            addAll(
                uiState.items
                    .map { it.category }
                    .filter { it.isNotBlank() }
                    .distinct()
                    .sorted()
            )
        }
    }

    val filteredItems = uiState.items.filter { item ->
        val query = uiState.searchQuery.trim().lowercase()

        val matchesSearch = if (query.isBlank()) {
            true
        } else {
            item.name?.lowercase()?.contains(query) == true ||
                    item.category.lowercase().contains(query) ||
                    (item.description?.lowercase()?.contains(query) == true)
        }

        val matchesCategory = selectedCategory == "ALL" ||
                item.category.equals(selectedCategory, ignoreCase = true)

        matchesSearch && matchesCategory
    }

    HandleBackPress(
        onBack = onBackClick
    )

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        OakHeader(onBackClick = onBackClick)

        Spacer(modifier = Modifier.height(4.dp))

        TitleText(
            text = "Menu Management",
            modifier = Modifier
                .padding(horizontal = 24.dp, vertical = 12.dp)
        )


        CategoryFilterBar(
            categories = categories,
            selectedCategory = selectedCategory,
            onCategorySelected = { selectedCategory = it }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 12.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PrimaryButton(
                    text = "Add Item",
                    onClick = {
                        viewModel.clearMessages()
                        showCreateDialog = true
                    },
                    modifier = Modifier.weight(1f)
                )

                SecondaryButton(
                    text = "Refresh",
                    onClick = { viewModel.loadMenuItems() },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            TextField(
                value = uiState.searchQuery,
                onValueChange = viewModel::updateSearchQuery,
                label = "Search menu items",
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
                        SubtitleText(text = "No menu items found")
                    }
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(
                            items = filteredItems,
                            key = { it.id!! }
                        ) { item ->
                            MenuItemManagementCard(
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
        MenuItemEditorDialog(
            title = "Create Menu Item",
            confirmText = "Create",
            initialName = "",
            initialDescription = "",
            initialPrice = "",
            initialCategory = "",
            initialType = "",
            initialCustomizations = emptyList(),
            initialImagePath = null,
            availableCategories = MenuItemCategory.entries.map { it.name },
            availableTypes = MenuItemTypes.entries.map { it.name },
            availableCustomizations = CustomizationType.entries.map { it.name },
            isSaving = uiState.isSaving,
            errorMessage = uiState.errorMessage,
            onDismiss = { showCreateDialog = false },
            onConfirm = { name, description, price, category, type, customizations, imageUri ->
                val imageFile = imageUri?.let { uriToFile(context, it) }

                viewModel.createMenuItem(
                    name = name,
                    description = description,
                    basePrice = price,
                    category = category,
                    type = type,
                    customizations = customizations,
                    imageFile = imageFile
                )
            }
        )
    }

    editingItem?.let { item ->
        MenuItemEditorDialog(
            title = "Edit Menu Item",
            confirmText = "Save",
            initialName = item.name ?: "",
            initialDescription = item.description ?: "",
            initialPrice = item.basePrice.toString(),
            initialCategory = item.category,
            initialType = item.type,
            initialCustomizations = item.customization,
            initialImagePath = item.imagePath,
            availableCategories = MenuItemCategory.entries.map { it.name },
            availableTypes = MenuItemTypes.entries.map { it.name },
            availableCustomizations = CustomizationType.entries.map { it.name },
            isSaving = uiState.isSaving,
            errorMessage = uiState.errorMessage,
            onDismiss = { editingItem = null },
            onConfirm = { name, description, price, category, _, customizations, imageUri ->
                val imageFile = imageUri?.let { uriToFile(context, it) }

                viewModel.updateMenuItem(
                    original = item,
                    name = name,
                    description = description,
                    basePrice = price,
                    category = category,
                    selectedCustomizations = customizations,
                    imageFile = imageFile
                )
            }
        )
    }

    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let { message ->
            showCreateDialog = false
            editingItem = null

            successDialogTitle = if (message.contains("created", ignoreCase = true)) {
                "Item Created"
            } else {
                "Item Updated"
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
            title = { Text("Delete Menu Item") },
            containerColor = Background,
            text = {
                Text("Are you sure you want to delete ${item.name}? If this item already exists in orders, it may be marked inactive instead.")
            },
            confirmButton = {
                PrimaryButton(
                    text = "Delete",
                    onClick = {
                        viewModel.deleteMenuItem(item.id)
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