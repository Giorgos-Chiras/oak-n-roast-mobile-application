package com.oaknroast.frontend.ui.screens.account

import OrderDTO
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.oaknroast.frontend.model.SavedOrderDTOs.SavedOrderDto
import com.oaknroast.frontend.repository.*
import com.oaknroast.frontend.ui.components.AccountSettings.*
import com.oaknroast.frontend.ui.components.AccountSettingsOptionButton
import com.oaknroast.frontend.ui.components.admin.SuccessDialog
import com.oaknroast.frontend.ui.components.savedOrder.DeleteSavedOrderDialog
import com.oaknroast.frontend.ui.components.savedOrder.ReorderSavedOrderDialog
import com.oaknroast.frontend.ui.screens.backup.BackupScreen
import com.oaknroast.frontend.ui.screens.checkout.ActiveOrderViewModel
import com.oaknroast.frontend.viewmodel.coupon.CouponViewModel
import com.oaknroast.frontend.viewmodel.coupon.CouponViewModelFactory
import com.oaknroast.frontend.viewmodel.order.OrderHistoryViewModel
import com.oaknroast.frontend.viewmodel.order.OrderHistoryViewModelFactory
import com.oaknroast.frontend.viewmodel.savedOrder.SavedOrdersViewModel
import com.oaknroast.frontend.viewmodel.savedOrder.SavedOrdersViewModelFactory
import com.oaknroast.frontend.viewmodel.storeInfo.StoreInfoUiState
import com.oaknroast.frontend.viewmodel.storeInfo.StoreInfoViewModel
import com.oaknroast.frontend.viewmodel.storeInfo.StoreInfoViewModelFactory
import com.oaknroast.frontend.viewmodel.user.AccountSettingsViewModel
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AccountSettingsScreen(
    viewModel: AccountSettingsViewModel,
    savedOrderRepository: SavedOrderRepository,
    orderRepository: OrderRepository,
    authRepository: AuthRepository,
    couponRepository: CouponRepository,
    activeOrderViewModel: ActiveOrderViewModel,
    storeInfoRepository: StoreInfoRepository,
    backupRepository: BackupRepository,
    onLogout: () -> Unit,
    onAccountDeleted: () -> Unit = {},
    isAdminView: Boolean = false,
    onSwitchToCashier: () -> Unit = {},
    onSwitchToAdmin: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsState()
    val activeOrder by activeOrderViewModel.activeOrder.collectAsState()

    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteWarningDialog by remember { mutableStateOf(false) }
    var showDeleteVerificationScreen by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showUpdateSuccessDialog by remember { mutableStateOf(false) }

    var currentSection by rememberSaveable { mutableStateOf(AccountSettingsSection.MENU) }
    var previousSection by rememberSaveable { mutableStateOf(AccountSettingsSection.MENU) }

    var selectedOrder by remember { mutableStateOf<OrderDTO?>(null) }

    var selectedSavedOrder by remember { mutableStateOf<SavedOrderDto?>(null) }
    var selectedSavedOrderDetails by remember { mutableStateOf<OrderDTO?>(null) }
    var showDeleteSavedOrderDialog by remember { mutableStateOf(false) }
    var showSavedOrderDeletedSuccessDialog by remember { mutableStateOf(false) }

    var showReorderSavedOrderDialog by remember { mutableStateOf(false) }
    var selectedReorderSavedOrder by remember { mutableStateOf<SavedOrderDto?>(null) }
    var selectedReorderOrder by remember { mutableStateOf<OrderDTO?>(null) }

    var pendingReorderedOrder by remember { mutableStateOf<OrderDTO?>(null) }

    val savedOrdersViewModel: SavedOrdersViewModel = viewModel(
        factory = SavedOrdersViewModelFactory(repository = savedOrderRepository)
    )

    val storeInfoViewModel: StoreInfoViewModel = viewModel(
        factory = StoreInfoViewModelFactory(repository = storeInfoRepository)
    )

    val savedOrdersUiState by savedOrdersViewModel.uiState.collectAsState()
    val storeUiState by storeInfoViewModel.uiState.collectAsState()

    val isStoreClosed = when (storeUiState) {
        is StoreInfoUiState.Success -> (storeUiState as StoreInfoUiState.Success).storeInfo.isClosed == true
        else -> true
    }

    val orderHistoryViewModel: OrderHistoryViewModel = viewModel(
        factory = OrderHistoryViewModelFactory(
            orderRepository = orderRepository,
            authRepository = authRepository
        )
    )

    val couponsViewModel: CouponViewModel = viewModel(
        factory = CouponViewModelFactory(repository = couponRepository)
    )
    val couponUiState by couponsViewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        activeOrderViewModel.loadActiveOrder()
    }

    LaunchedEffect(activeOrder) {
        savedOrdersViewModel.setHasActiveOrder(activeOrder != null)
    }

    if (uiState.isLoading && !showDeleteVerificationScreen) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (showDeleteVerificationScreen) {
            DeleteAccountVerificationScreen(
                phoneNumber = uiState.user?.phoneNumber.orEmpty(),
                isDeleting = uiState.isDeleting,
                errorMessage = uiState.errorMessage,
                onBack = {
                    showDeleteVerificationScreen = false
                    viewModel.clearMessage()
                },
                onVerificationSuccess = {
                    viewModel.deleteAccount()
                }
            )
        } else {
            when (currentSection) {
                AccountSettingsSection.MENU -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 20.dp, vertical = 16.dp)
                        ) {
                            uiState.user?.let { user ->
                                AccountInfoCard(
                                    user = user,
                                    onEditClick = { showEditDialog = true }
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                if (user.role.equals("CUSTOMER", ignoreCase = true)) {
                                    AccountSettingsOptionButton(
                                        title = "Order History",
                                        subtitle = "View your previous orders",
                                        onClick = {
                                            orderHistoryViewModel.loadOrders()
                                            currentSection = AccountSettingsSection.ORDER_HISTORY
                                        }
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    AccountSettingsOptionButton(
                                        title = "Saved Orders",
                                        subtitle = "View and reorder your saved orders",
                                        onClick = {
                                            activeOrderViewModel.loadActiveOrder()
                                            savedOrdersViewModel.loadSavedOrders()
                                            currentSection = AccountSettingsSection.SAVED_ORDERS
                                        }
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    AccountSettingsOptionButton(
                                        title = "Redeemed Coupons",
                                        subtitle = "View coupons you have already used",
                                        onClick = {
                                            couponsViewModel.loadCoupons(userId = user.id, redeemed = true)
                                            currentSection = AccountSettingsSection.REDEEMED_COUPONS
                                        }
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    AccountSettingsOptionButton(
                                        title = "FAQ",
                                        subtitle = "Get help with common questions",
                                        onClick = {
                                            currentSection = AccountSettingsSection.FAQ
                                        }
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))
                                }

                                if (user.role.equals("ADMIN", ignoreCase = true)) {
                                    AccountSettingsOptionButton(
                                        title = if (isAdminView) "Switch to Cashier" else "Switch to Admin",
                                        subtitle = if (isAdminView) {
                                            "Open the cashier interface"
                                        } else {
                                            "Open the admin interface"
                                        },
                                        onClick = {
                                            if (isAdminView) onSwitchToCashier() else onSwitchToAdmin()
                                        }
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    AccountSettingsOptionButton(
                                        title = "Backups",
                                        subtitle = "Create, refresh, and restore system backups",
                                        onClick = {
                                            currentSection = AccountSettingsSection.BACKUPS
                                        }
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))
                                }

                                AccountSettingsOptionButton(
                                    title = "Logout",
                                    subtitle = "Sign out of your account",
                                    onClick = { showLogoutDialog = true }
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                AccountSettingsOptionButton(
                                    title = "Delete Account",
                                    subtitle = "Permanently delete your account.",
                                    onClick = { showDeleteWarningDialog = true },
                                    danger = true
                                )
                            }
                        }
                    }
                }

                AccountSettingsSection.ORDER_HISTORY -> {
                    AccountOrderHistoryScreen(
                        viewModel = orderHistoryViewModel,
                        onBackClick = {
                            currentSection = AccountSettingsSection.MENU
                        },
                        onOrderClick = { order ->
                            selectedOrder = order
                            previousSection = AccountSettingsSection.ORDER_HISTORY
                            currentSection = AccountSettingsSection.ORDER_DETAILS
                        }
                    )
                }

                AccountSettingsSection.ORDER_DETAILS -> {
                    selectedOrder?.let { order ->
                        AccountOrderDetailsScreen(
                            order = order,
                            onBackClick = {
                                currentSection = previousSection
                            }
                        )
                    }
                }

                AccountSettingsSection.SAVED_ORDERS -> {
                    AccountSavedOrdersScreen(
                        savedOrders = savedOrdersUiState.savedOrders,
                        orderRepository = orderRepository,
                        isLoading = savedOrdersUiState.isLoading,
                        errorMessage = savedOrdersUiState.errorMessage,
                        isDeleting = savedOrdersUiState.isDeleting,
                        isReordering = savedOrdersUiState.isReordering,
                        hasActiveOrder = savedOrdersUiState.hasActiveOrder,
                        showReorderSuccessDialog = savedOrdersUiState.showReorderSuccessDialog,
                        reorderSuccessMessage = savedOrdersUiState.reorderSuccessMessage,
                        onDismissReorderSuccessDialog = {
                            savedOrdersViewModel.dismissReorderSuccessDialog()

                            pendingReorderedOrder?.let { reorderedOrder ->
                                selectedOrder = reorderedOrder
                                previousSection = AccountSettingsSection.SAVED_ORDERS
                                currentSection = AccountSettingsSection.ORDER_DETAILS
                                pendingReorderedOrder = null
                            }
                        },
                        onBackClick = {
                            currentSection = AccountSettingsSection.MENU
                        },
                        onViewClick = { savedOrder, order ->
                            selectedSavedOrder = savedOrder
                            selectedSavedOrderDetails = order
                            currentSection = AccountSettingsSection.SAVED_ORDER_DETAILS
                        },
                        onReorderClick = { savedOrder, order ->
                            selectedReorderSavedOrder = savedOrder
                            selectedReorderOrder = order
                            showReorderSavedOrderDialog = true
                        },
                        onDeleteClick = { savedOrder ->
                            selectedSavedOrder = savedOrder
                            showDeleteSavedOrderDialog = true
                        },
                        isStoreClosed = isStoreClosed
                    )
                }

                AccountSettingsSection.SAVED_ORDER_DETAILS -> {
                    val savedOrder = selectedSavedOrder
                    val order = selectedSavedOrderDetails

                    if (savedOrder != null && order != null) {
                        AccountSavedOrderDetailsScreen(
                            savedOrder = savedOrder,
                            order = order,
                            onBackClick = {
                                currentSection = AccountSettingsSection.SAVED_ORDERS
                            },
                            onReorderClick = {
                                selectedReorderSavedOrder = savedOrder
                                selectedReorderOrder = order
                                showReorderSavedOrderDialog = true
                            },
                            onDeleteClick = {
                                showDeleteSavedOrderDialog = true
                            },
                            isDeleting = savedOrdersUiState.isDeleting,
                            isReordering = savedOrdersUiState.isReordering
                        )
                    }
                }

                AccountSettingsSection.FAQ -> {
                    AccountFaqScreen(
                        onBackClick = {
                            currentSection = AccountSettingsSection.MENU
                        }
                    )
                }

                AccountSettingsSection.REDEEMED_COUPONS -> {
                    AccountRedeemedCouponsScreen(
                        couponUiState = couponUiState,
                        onBackClick = {
                            currentSection = AccountSettingsSection.MENU
                        },
                        onRetry = {
                            uiState.user?.id?.let { userId ->
                                couponsViewModel.loadCoupons(userId = userId, redeemed = true)
                            }
                        }
                    )
                }

                AccountSettingsSection.BACKUPS -> {
                    BackupScreen(
                        repository = backupRepository,
                        onBackClick = {
                            currentSection = AccountSettingsSection.MENU
                        }
                    )
                }
            }
        }

        val user = uiState.user

        if (showEditDialog && user != null) {
            EditProfileDialog(
                user = user,
                isSaving = uiState.isSaving,
                onDismiss = {
                    showEditDialog = false
                    viewModel.clearMessage()
                },
                onSave = { fullName, email ->
                    viewModel.updateProfile(fullName, email)
                }
            )
        }

        if (showDeleteWarningDialog) {
            DeleteAccountWarningDialog(
                phoneNumber = uiState.user?.phoneNumber.orEmpty(),
                onDismiss = {
                    showDeleteWarningDialog = false
                },
                onContinue = {
                    showDeleteWarningDialog = false
                    showDeleteVerificationScreen = true
                    viewModel.clearMessage()
                }
            )
        }

        if (showReorderSavedOrderDialog && selectedReorderSavedOrder != null && selectedReorderOrder != null) {
            ReorderSavedOrderDialog(
                savedOrderName = selectedReorderSavedOrder!!.name,
                order = selectedReorderOrder!!,
                isSubmitting = savedOrdersUiState.isReordering,
                onDismiss = {
                    showReorderSavedOrderDialog = false
                    savedOrdersViewModel.clearMessages()
                },
                onConfirm = { pickupTime ->
                    savedOrdersViewModel.reorderSavedOrder(
                        savedOrderId = selectedReorderSavedOrder!!.id,
                        pickupTime = pickupTime
                    ) { reorderedOrder ->
                        activeOrderViewModel.setActiveOrder(reorderedOrder)
                        showReorderSavedOrderDialog = false
                        pendingReorderedOrder = reorderedOrder
                    }
                }
            )
        }

        if (showLogoutDialog) {
            LogoutDialog(
                onDismiss = { showLogoutDialog = false },
                onConfirm = {
                    showLogoutDialog = false
                    onLogout()
                }
            )
        }

        if (showUpdateSuccessDialog) {
            SuccessDialog(
                title = "Profile Updated",
                message = "Your account information was updated successfully.",
                onDismiss = {
                    showUpdateSuccessDialog = false
                    viewModel.clearMessage()
                }
            )
        }

        if (showDeleteSavedOrderDialog && selectedSavedOrder != null) {
            DeleteSavedOrderDialog(
                isDeleting = savedOrdersUiState.isDeleting,
                onDismiss = {
                    showDeleteSavedOrderDialog = false
                    savedOrdersViewModel.clearMessages()
                },
                onConfirmDelete = {
                    savedOrdersViewModel.deleteSavedOrder(selectedSavedOrder!!.id)
                }
            )
        }

        if (showSavedOrderDeletedSuccessDialog) {
            SuccessDialog(
                title = "Saved Order Deleted",
                message = "The saved order was deleted successfully.",
                onDismiss = {
                    showSavedOrderDeletedSuccessDialog = false
                    savedOrdersViewModel.clearMessages()
                }
            )
        }

        LaunchedEffect(uiState.accountDeleted) {
            if (uiState.accountDeleted) {
                onAccountDeleted()
            }
        }

        LaunchedEffect(uiState.isDeleting, uiState.successMessage) {
            if (
                !uiState.isDeleting &&
                uiState.successMessage?.contains("scheduled for deletion", ignoreCase = true) == true
            ) {
                showDeleteVerificationScreen = false
            }
        }

        LaunchedEffect(uiState.isSaving, uiState.successMessage) {
            if (!uiState.isSaving && uiState.successMessage == "Profile updated successfully.") {
                showEditDialog = false
                showUpdateSuccessDialog = true
            }
        }

        LaunchedEffect(savedOrdersUiState.successMessage) {
            if (savedOrdersUiState.successMessage == "Saved order deleted.") {
                showDeleteSavedOrderDialog = false
                showSavedOrderDeletedSuccessDialog = true

                if (currentSection == AccountSettingsSection.SAVED_ORDER_DETAILS) {
                    currentSection = AccountSettingsSection.SAVED_ORDERS
                }

                savedOrdersViewModel.loadSavedOrders()
            }
        }
    }
}