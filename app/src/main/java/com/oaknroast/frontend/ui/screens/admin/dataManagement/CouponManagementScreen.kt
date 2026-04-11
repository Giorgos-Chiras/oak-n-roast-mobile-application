package com.oaknroast.frontend.ui.screens.admin.dataManagement

import OakHeader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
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
import com.oaknroast.frontend.ui.components.EnumSelectionField
import com.oaknroast.frontend.ui.components.admin.SuccessDialog
import com.oaknroast.frontend.ui.components.admin.dataManagement.coupon.AssignCouponToSelectedUsersDialog
import com.oaknroast.frontend.ui.components.admin.dataManagement.coupon.CouponAssignDialog
import com.oaknroast.frontend.ui.components.admin.dataManagement.coupon.CouponEditorDialog
import com.oaknroast.frontend.ui.components.admin.dataManagement.coupon.CouponManagementCard
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TextField
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.viewmodel.coupon.CouponsManagementViewModel
import com.oaknroast.frontend.viewmodel.coupon.CouponsManagementViewModelFactory
import java.time.LocalDate

enum class CouponVisibilityFilter {
    VALID,
    EXPIRED_OR_INVALID,
    ALL
}

@OptIn(ExperimentalMaterial3Api::class)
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

    HandleBackPress(
        onBack = onBackClick
    )

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        OakHeader(onBackClick = onBackClick)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            TitleText(text = "Coupons Management")
            Spacer(modifier = Modifier.height(8.dp))
            SubtitleText(text = "Create, edit, assign, and manage coupons")

            Spacer(modifier = Modifier.height(20.dp))

            TextField(
                value = uiState.searchQuery,
                onValueChange = viewModel::updateSearchQuery,
                label = "Search coupons",
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            EnumSelectionField(
                label = "Filter",
                selectedValue = selectedFilter.name,
                options = CouponVisibilityFilter.entries.map { it.name },
                onValueSelected = { selectedFilter = CouponVisibilityFilter.valueOf(it) },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PrimaryButton(
                    text = "Add Coupon",
                    onClick = {
                        viewModel.clearMessages()
                        showCreateDialog = true
                    },
                    modifier = Modifier.weight(1f)
                )

                SecondaryButton(
                    text = "Refresh",
                    onClick = {
                        viewModel.loadCoupons()
                        viewModel.loadUsers()
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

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
                        verticalArrangement = Arrangement.spacedBy(12.dp)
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
            title = { Text("Delete Coupon") },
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