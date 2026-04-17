package com.oaknroast.frontend.ui.screens.account

import OrderDTO
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.oaknroast.frontend.repository.*
import com.oaknroast.frontend.ui.components.AccountSettings.*
import com.oaknroast.frontend.ui.components.AccountSettingsOptionButton
import com.oaknroast.frontend.ui.components.admin.SuccessDialog
import com.oaknroast.frontend.ui.screens.backup.BackupScreen
import com.oaknroast.frontend.ui.screens.checkout.ActiveOrderViewModel
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.utils.downloadPdf
import com.oaknroast.frontend.viewmodel.coupon.CouponViewModel
import com.oaknroast.frontend.viewmodel.coupon.CouponViewModelFactory
import com.oaknroast.frontend.viewmodel.order.OrderHistoryViewModel
import com.oaknroast.frontend.viewmodel.order.OrderHistoryViewModelFactory
import com.oaknroast.frontend.viewmodel.savedOrder.SavedOrdersViewModel
import com.oaknroast.frontend.viewmodel.savedOrder.SavedOrdersViewModelFactory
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
    onHeaderBackActionChange: (((() -> Unit)?) -> Unit)? = null
) {
    val uiState by viewModel.uiState.collectAsState()
    val activeOrder by activeOrderViewModel.activeOrder.collectAsState()
    val context = LocalContext.current

    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteWarningDialog by remember { mutableStateOf(false) }
    var showDeleteVerificationScreen by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showUpdateSuccessDialog by remember { mutableStateOf(false) }
    var showHelpDownloadDialog by remember { mutableStateOf(false) }

    var helpPdfUrl by remember { mutableStateOf("") }
    var helpPdfFileName by remember { mutableStateOf("help-guide.pdf") }
    var helpDialogTitle by remember { mutableStateOf("Download Help PDF") }
    var helpDialogMessage by remember { mutableStateOf("A help PDF will be downloaded to your device.") }

    var currentSection by rememberSaveable { mutableStateOf(AccountSettingsSection.MENU) }
    var previousSection by rememberSaveable { mutableStateOf(AccountSettingsSection.MENU) }

    var selectedOrder by remember { mutableStateOf<OrderDTO?>(null) }

    val savedOrdersViewModel: SavedOrdersViewModel = viewModel(
        factory = SavedOrdersViewModelFactory(repository = savedOrderRepository)
    )

    val storeInfoViewModel: StoreInfoViewModel = viewModel(
        factory = StoreInfoViewModelFactory(repository = storeInfoRepository)
    )

    val savedOrdersUiState by savedOrdersViewModel.uiState.collectAsState()
    val storeUiState by storeInfoViewModel.uiState.collectAsState()

    val customerPdf = "https://firebasestorage.googleapis.com/v0/b/oak-n-roast-mobile-application.firebasestorage.app/o/%CE%A0%CF%81%CF%8C%CF%84%CF%85%CF%80%CE%BF%20%CE%95%CE%B3%CE%B3%CF%81%CE%AC%CF%86%CE%BF%CF%85%20%CE%A3%CF%87%CE%B5%CE%B4%CE%AF%CE%B1%CF%83%CE%B7%CF%82.pdf?alt=media&token=94eb6490-d7a0-4222-955c-6dc8aabe4976"
    val cashierPdf = "https://firebasestorage.googleapis.com/v0/b/oak-n-roast-mobile-application.firebasestorage.app/o/%CE%A0%CF%81%CF%8C%CF%84%CF%85%CF%80%CE%BF%20%CE%95%CE%B3%CE%B3%CF%81%CE%AC%CF%86%CE%BF%CF%85%20%CE%A3%CF%87%CE%B5%CE%B4%CE%AF%CE%B1%CF%83%CE%B7%CF%82.pdf?alt=media&token=94eb6490-d7a0-4222-955c-6dc8aabe4976"
    val adminPdf = "https://firebasestorage.googleapis.com/v0/b/oak-n-roast-mobile-application.firebasestorage.app/o/%CE%A0%CF%81%CF%8C%CF%84%CF%85%CF%80%CE%BF%20%CE%95%CE%B3%CE%B3%CF%81%CE%AC%CF%86%CE%BF%CF%85%20%CE%A3%CF%87%CE%B5%CE%B4%CE%AF%CE%B1%CF%83%CE%B7%CF%82.pdf?alt=media&token=94eb6490-d7a0-4222-955c-6dc8aabe4976"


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

    DisposableEffect(currentSection, previousSection, showDeleteVerificationScreen) {
        val backAction: (() -> Unit)? =
            if (showDeleteVerificationScreen) {
                {
                    showDeleteVerificationScreen = false
                    viewModel.clearMessage()
                }
            } else {
                when (currentSection) {
                    AccountSettingsSection.MENU -> null

                    AccountSettingsSection.ORDER_HISTORY,
                    AccountSettingsSection.FAQ,
                    AccountSettingsSection.REDEEMED_COUPONS,
                    AccountSettingsSection.BACKUPS -> {
                        { currentSection = AccountSettingsSection.MENU }
                    }

                    AccountSettingsSection.ORDER_DETAILS -> {
                        { currentSection = previousSection }
                    }
                }
            }

        onHeaderBackActionChange?.invoke(backAction)

        onDispose {
            onHeaderBackActionChange?.invoke(null)
        }
    }

    if (uiState.isLoading && !showDeleteVerificationScreen) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = OakOrange)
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
                                        icon = Icons.Outlined.ReceiptLong,
                                        onClick = {
                                            orderHistoryViewModel.loadOrders()
                                            currentSection = AccountSettingsSection.ORDER_HISTORY
                                        }
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    AccountSettingsOptionButton(
                                        title = "Redeemed Coupons",
                                        subtitle = "View coupons you have already used",
                                        icon = Icons.Outlined.LocalOffer,
                                        onClick = {
                                            couponsViewModel.loadCoupons(userId = user.id, redeemed = true)
                                            currentSection = AccountSettingsSection.REDEEMED_COUPONS
                                        }
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    AccountSettingsOptionButton(
                                        title = "FAQ",
                                        subtitle = "Get help with common questions",
                                        icon = Icons.Outlined.HelpOutline,
                                        onClick = {
                                            currentSection = AccountSettingsSection.FAQ
                                        }
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    AccountSettingsOptionButton(
                                        title = "Help",
                                        subtitle = "Download the help manual",
                                        icon = Icons.Outlined.PictureAsPdf,
                                        onClick = {
                                            helpPdfUrl = customerPdf
                                            helpPdfFileName = "customer-help-manual.pdf"
                                            helpDialogTitle = "Download Manual PDF"
                                            helpDialogMessage = "This will download the customer manual PDF to your Downloads folder."
                                            showHelpDownloadDialog = true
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
                                        icon = if (isAdminView) {
                                            Icons.Outlined.PointOfSale
                                        } else {
                                            Icons.Outlined.AdminPanelSettings
                                        },
                                        onClick = {
                                            if (isAdminView) onSwitchToCashier() else onSwitchToAdmin()
                                        }
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    AccountSettingsOptionButton(
                                        title = "Backups",
                                        subtitle = "Create, and restore system backups",
                                        icon = Icons.Outlined.Storage,
                                        onClick = {
                                            currentSection = AccountSettingsSection.BACKUPS
                                        }
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    AccountSettingsOptionButton(
                                        title = "Help",
                                        subtitle = if (isAdminView) {
                                            "Download the admin manual"
                                        } else {
                                            "Download the cashier manual"
                                        },
                                        icon = Icons.Outlined.PictureAsPdf,
                                        onClick = {
                                            if (isAdminView) {
                                                helpPdfUrl = adminPdf
                                                helpPdfFileName = "admin-help-manual.pdf"
                                                helpDialogTitle = "Download Admin Manual PDF"
                                                helpDialogMessage = "This will download the admin manual PDF to your Downloads folder."
                                            } else {
                                                helpPdfUrl = cashierPdf
                                                helpPdfFileName = "cashier-help-manual.pdf"
                                                helpDialogTitle = "Download Cashier Manual PDF"
                                                helpDialogMessage = "This will download the cashier manual PDF to your Downloads folder."
                                            }
                                            showHelpDownloadDialog = true
                                        }
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))
                                }

                                if (user.role.equals("CASHIER", ignoreCase = true)) {
                                    AccountSettingsOptionButton(
                                        title = "Help",
                                        subtitle = "Download the cashier manual",
                                        icon = Icons.Outlined.PictureAsPdf,
                                        onClick = {
                                            helpPdfUrl = cashierPdf
                                            helpPdfFileName = "cashier-help-manual.pdf"
                                            helpDialogTitle = "Download Cashier Manual PDF"
                                            helpDialogMessage =
                                                "This will download the cashier manual PDF to your Downloads folder."
                                            showHelpDownloadDialog = true
                                        }
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))
                                }

                                AccountSettingsOptionButton(
                                    title = "Logout",
                                    subtitle = "Sign out of your account",
                                    icon = Icons.Outlined.Logout,
                                    onClick = { showLogoutDialog = true }
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                AccountSettingsOptionButton(
                                    title = "Delete Account",
                                    subtitle = "Permanently delete your account.",
                                    icon = Icons.Outlined.DeleteOutline,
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

        if (showLogoutDialog) {
            LogoutDialog(
                onDismiss = { showLogoutDialog = false },
                onConfirm = {
                    showLogoutDialog = false
                    onLogout()
                }
            )
        }

        if (showHelpDownloadDialog) {
            HelpPdfDownloadDialog(
                title = helpDialogTitle,
                message = helpDialogMessage,
                onDismiss = {
                    showHelpDownloadDialog = false
                },
                onConfirm = {
                    showHelpDownloadDialog = false
                    downloadPdf(
                        context = context,
                        url = helpPdfUrl,
                        fileName = helpPdfFileName
                    )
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
                savedOrdersViewModel.loadSavedOrders()
            }
        }
    }
}
