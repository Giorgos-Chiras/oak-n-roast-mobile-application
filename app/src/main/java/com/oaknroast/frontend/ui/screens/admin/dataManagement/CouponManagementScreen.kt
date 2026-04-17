package com.oaknroast.frontend.ui.screens.admin.dataManagement

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import com.oaknroast.frontend.model.CouponDTOs.DTO.CouponDTO
import com.oaknroast.frontend.model.CouponType
import com.oaknroast.frontend.repository.CouponRepository
import com.oaknroast.frontend.repository.UserRepository
import com.oaknroast.frontend.ui.components.admin.SuccessDialog
import com.oaknroast.frontend.ui.components.admin.dataManagement.coupon.AssignCouponToSelectedUsersDialog
import com.oaknroast.frontend.ui.components.admin.dataManagement.coupon.CouponAssignDialog
import com.oaknroast.frontend.ui.components.admin.dataManagement.coupon.CouponEditorDialog
import com.oaknroast.frontend.ui.components.admin.dataManagement.coupon.CouponManagementCard
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.menu.CategoryFilterBar
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TextField
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.viewmodel.coupon.CouponsManagementViewModel
import com.oaknroast.frontend.viewmodel.coupon.CouponsManagementViewModelFactory
import java.time.LocalDate

enum class CouponVisibilityFilter {
    VALID,
    EXPIRED_OR_INVALID,
    ALL
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun CouponsManagementScreen(
    couponRepository: CouponRepository,
    userRepository: UserRepository,
    onBackClick: (() -> Unit)? = null
) {
    val viewModel: CouponsManagementViewModel = viewModel(
        factory = CouponsManagementViewModelFactory(couponRepository, userRepository)
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val availableUsers by viewModel.availableUsers.collectAsStateWithLifecycle()

    var showCreateDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<CouponDTO?>(null) }
    var deletingItem by remember { mutableStateOf<CouponDTO?>(null) }
    var assigningItem by remember { mutableStateOf<CouponDTO?>(null) }

    var showAssignSelectionDialog by remember { mutableStateOf(false) }
    var showAssignAllConfirmDialog by remember { mutableStateOf(false) }

    var showSuccessDialog by remember { mutableStateOf(false) }
    var successDialogTitle by remember { mutableStateOf("") }
    var successDialogMessage by remember { mutableStateOf("") }

    var selectedFilter by remember { mutableStateOf(CouponVisibilityFilter.VALID) }
    var isRefreshing by remember { mutableStateOf(false) }

    val filteredItems = uiState.items
        .filter { item ->
            val query = uiState.searchQuery.trim().lowercase()

            val matchesSearch = if (query.isBlank()) {
                true
            } else {
                item.name.lowercase().contains(query) ||
                        item.type.lowercase().contains(query) ||
                        item.redemptionDescription.lowercase().contains(query) ||
                        (item.description?.lowercase()?.contains(query) == true)
            }

            val isExpired = item.expiryDate
                ?.takeIf { it.isNotBlank() }
                ?.let {
                    try {
                        LocalDate.parse(it).isBefore(LocalDate.now())
                    } catch (_: Exception) {
                        false
                    }
                } ?: false

            val isValidAndNotExpired = item.valid && !isExpired
            val isExpiredOrInvalid = !item.valid || isExpired

            val matchesFilter = when (selectedFilter) {
                CouponVisibilityFilter.VALID -> isValidAndNotExpired
                CouponVisibilityFilter.EXPIRED_OR_INVALID -> isExpiredOrInvalid
                CouponVisibilityFilter.ALL -> true
            }

            matchesSearch && matchesFilter
        }
        .sortedWith(
            compareBy<CouponDTO> { item ->
                item.expiryDate
                    ?.takeIf { it.isNotBlank() }
                    ?.let {
                        try {
                            LocalDate.parse(it)
                        } catch (_: Exception) {
                            LocalDate.MAX
                        }
                    } ?: LocalDate.MAX
            }.thenBy { item ->
                item.name.lowercase()
            }
        )

    val pullRefreshState = rememberPullRefreshState(
        refreshing = isRefreshing,
        onRefresh = {
            isRefreshing = true
            viewModel.loadCoupons()
            viewModel.loadUsers()
        }
    )

    LaunchedEffect(uiState.isLoading) {
        if (!uiState.isLoading) {
            isRefreshing = false
        }
    }

    HandleBackPress(
        onBack = onBackClick
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pullRefresh(pullRefreshState)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
                TitleText(text = "Coupons Management")
                Spacer(modifier = Modifier.height(8.dp))


                CategoryFilterBar(
                    categories = CouponVisibilityFilter.entries.map { it.name },
                    selectedCategory = selectedFilter.name,
                    onCategorySelected = { selectedFilter = CouponVisibilityFilter.valueOf(it) }
                )

                Spacer(modifier = Modifier.height(16.dp))

                TextField(
                    value = uiState.searchQuery,
                    onValueChange = viewModel::updateSearchQuery,
                    label = "Search coupons",
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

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
                            SubtitleText(
                                text = when (selectedFilter) {
                                    CouponVisibilityFilter.VALID -> "No valid coupons found"
                                    CouponVisibilityFilter.EXPIRED_OR_INVALID -> "No expired or invalid coupons found"
                                    CouponVisibilityFilter.ALL -> "No coupons found"
                                }
                            )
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
                                key = { it.id }
                            ) { item ->
                                CouponManagementCard(
                                    item = item,
                                    onEditClick = {
                                        viewModel.clearMessages()
                                        editingItem = item
                                    },
                                    onDeleteClick = {
                                        viewModel.clearMessages()
                                        deletingItem = item
                                    },
                                    onToggleValidityClick = {
                                        viewModel.toggleValidity(item.id)
                                    },
                                    onAssignClick = {
                                        viewModel.clearMessages()
                                        assigningItem = item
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
                    contentDescription = "Add coupon",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }

    if (showCreateDialog) {
        CouponEditorDialog(
            title = "Create Coupon",
            confirmText = "Create",
            initialName = "",
            initialDescription = "",
            initialType = "",
            initialRedemptionDescription = "",
            initialValid = true,
            initialExpiryDate = "",
            availableTypes = CouponType.entries.map { it.name },
            isSaving = uiState.isSaving,
            errorMessage = uiState.errorMessage,
            showValidityToggle = true,
            onDismiss = { showCreateDialog = false },
            onConfirm = { name, description, type, redemptionDescription, valid, expiryDate ->
                viewModel.createCoupon(
                    name = name,
                    description = description,
                    type = type,
                    redemptionDescription = redemptionDescription,
                    valid = valid,
                    expiryDate = expiryDate
                )
            }
        )
    }

    editingItem?.let { item ->
        CouponEditorDialog(
            title = "Edit Coupon",
            confirmText = "Save",
            initialName = item.name,
            initialDescription = item.description ?: "",
            initialType = item.type,
            initialRedemptionDescription = item.redemptionDescription,
            initialValid = item.valid,
            initialExpiryDate = item.expiryDate ?: "",
            availableTypes = CouponType.entries.map { it.name },
            isSaving = uiState.isSaving,
            errorMessage = uiState.errorMessage,
            showValidityToggle = false,
            onDismiss = { editingItem = null },
            onConfirm = { name, description, type, redemptionDescription, _, expiryDate ->
                viewModel.updateCoupon(
                    original = item,
                    name = name,
                    description = description,
                    type = type,
                    redemptionDescription = redemptionDescription,
                    expiryDate = expiryDate
                )
            }
        )
    }

    assigningItem?.let { item ->
        CouponAssignDialog(
            couponName = item.name,
            isSaving = uiState.isSaving,
            errorMessage = uiState.errorMessage,
            onDismiss = { assigningItem = null },
            onAssignToAllClick = {
                showAssignAllConfirmDialog = true
            },
            onAssignToSelectedClick = {
                showAssignSelectionDialog = true
            }
        )
    }

    if (showAssignAllConfirmDialog && assigningItem != null) {
        AlertDialog(
            onDismissRequest = { showAssignAllConfirmDialog = false },
            containerColor = Color.White,
            title = { Text("Assign Coupon to All") },
            text = {
                Text("Assign this coupon to all customers? Users who already have it will be skipped.")
            },
            confirmButton = {
                PrimaryButton(
                    text = if (uiState.isSaving) "Assigning..." else "Confirm",
                    onClick = {
                        assigningItem?.let { coupon ->
                            viewModel.assignCouponToAllCustomersSkippingExisting(coupon.id)
                        }
                        showAssignAllConfirmDialog = false
                    }
                )
            },
            dismissButton = {
                SecondaryButton(
                    text = "Cancel",
                    onClick = { showAssignAllConfirmDialog = false }
                )
            }
        )
    }

    if (showAssignSelectionDialog && assigningItem != null) {
        AssignCouponToSelectedUsersDialog(
            couponName = assigningItem!!.name,
            users = availableUsers,
            isSaving = uiState.isSaving,
            errorMessage = uiState.errorMessage,
            onDismiss = { showAssignSelectionDialog = false },
            onAssign = { selectedUserIds ->
                viewModel.assignCouponToManyUsersSkippingExisting(
                    userIds = selectedUserIds,
                    couponId = assigningItem!!.id
                )
                showAssignSelectionDialog = false
            }
        )
    }

    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let { message ->
            showCreateDialog = false
            editingItem = null
            assigningItem = null
            showAssignSelectionDialog = false
            showAssignAllConfirmDialog = false

            successDialogTitle = when {
                message.contains("created", ignoreCase = true) -> "Coupon Created"
                message.contains("updated", ignoreCase = true) -> "Coupon Updated"
                message.contains("deleted", ignoreCase = true) -> "Coupon Deleted"
                message.contains("assigned", ignoreCase = true) -> "Coupon Assigned"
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
            title = { TitleText("Delete Coupon") },
            text = {
                Text("Are you sure you want to delete ${item.name}?")
            },
            confirmButton = {
                PrimaryButton(
                    text = "Delete",
                    onClick = {
                        viewModel.deleteCoupon(item.id)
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