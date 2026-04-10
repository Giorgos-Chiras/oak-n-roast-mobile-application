package com.oaknroast.frontend.ui.screens

import OakHeader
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
import com.oaknroast.frontend.model.UserDTOs.UserResponse
import com.oaknroast.frontend.repository.AuthRepository
import com.oaknroast.frontend.repository.OrderRepository
import com.oaknroast.frontend.ui.components.AccountSettings.*
import com.oaknroast.frontend.ui.components.AccountSettingsOptionButton
import com.oaknroast.frontend.ui.components.admin.SuccessDialog
import com.oaknroast.frontend.viewmodel.order.OrderHistoryViewModel
import com.oaknroast.frontend.viewmodel.order.OrderHistoryViewModelFactory
import com.oaknroast.frontend.viewmodel.user.AccountSettingsViewModel

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AccountSettingsScreen(
    viewModel: AccountSettingsViewModel,
    orderRepository: OrderRepository,
    authRepository: AuthRepository,
    onLogout: () -> Unit,
    onAccountDeleted: () -> Unit = {},
    isAdminView: Boolean = false,
    onSwitchToCashier: () -> Unit = {},
    onSwitchToAdmin: () -> Unit = {},
    canSwitchToAdmin: Boolean = false
) {
    val uiState by viewModel.uiState.collectAsState()

    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showUpdateSuccessDialog by remember { mutableStateOf(false) }

    var currentSection by rememberSaveable { mutableStateOf(AccountSettingsSection.MENU) }
    var selectedOrder by remember { mutableStateOf<OrderDTO?>(null) }

    val orderHistoryViewModel: OrderHistoryViewModel = viewModel(
        factory = OrderHistoryViewModelFactory(
            orderRepository = orderRepository,
            authRepository = authRepository
        )
    )



    if (uiState.isLoading) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        when (currentSection) {
            AccountSettingsSection.MENU -> {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    OakHeader()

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
                                        currentSection = AccountSettingsSection.ORDER_HISTORY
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
                            }

                            AccountSettingsOptionButton(
                                title = "Logout",
                                subtitle = "Sign out of your account",
                                onClick = { showLogoutDialog = true }
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            AccountSettingsOptionButton(
                                title = "Delete Account",
                                subtitle = "Disable your account and schedule permanent deletion after 14 days",
                                onClick = { showDeleteDialog = true },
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
                        currentSection = AccountSettingsSection.ORDER_DETAILS
                    }
                )
            }

            AccountSettingsSection.ORDER_DETAILS -> {
                selectedOrder?.let { order ->
                    AccountOrderDetailsScreen(
                        order = order,
                        onBackClick = {
                            currentSection = AccountSettingsSection.ORDER_HISTORY
                        }
                    )
                }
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

    if (showDeleteDialog) {
        DeleteAccountDialog(
            isDeleting = uiState.isDeleting,
            onDismiss = {
                showDeleteDialog = false
                viewModel.clearMessage()
            },
            onConfirmDelete = {
                viewModel.deleteAccount()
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

    LaunchedEffect(uiState.accountDeleted) {
        if (uiState.accountDeleted) {
            onAccountDeleted()
        }
    }

    LaunchedEffect(uiState.isDeleting, uiState.successMessage) {
        if (!uiState.isDeleting &&
            uiState.successMessage?.contains("scheduled for deletion", ignoreCase = true) == true
        ) {
            showDeleteDialog = false
        }
    }

    LaunchedEffect(uiState.isSaving, uiState.successMessage) {
        if (!uiState.isSaving && uiState.successMessage == "Profile updated successfully.") {
            showEditDialog = false
            showUpdateSuccessDialog = true
        }
    }
}

fun UserResponse.isCustomer(): Boolean = role.equals("CUSTOMER", ignoreCase = true)
fun UserResponse.isAdmin(): Boolean = role.equals("ADMIN", ignoreCase = true)
fun UserResponse.isCashier(): Boolean = role.equals("CASHIER", ignoreCase = true)