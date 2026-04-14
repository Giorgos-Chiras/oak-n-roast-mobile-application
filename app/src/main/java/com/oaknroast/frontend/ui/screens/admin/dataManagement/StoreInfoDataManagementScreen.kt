package com.oaknroast.frontend.ui.screens.admin.dataManagement


import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.oaknroast.frontend.BackHandler.HandleBackPress
import com.oaknroast.frontend.model.StoreInfoDTOs.StoreInfoDTO
import com.oaknroast.frontend.model.StoreInfoDTOs.StoreInfoUpdateDTO
import com.oaknroast.frontend.repository.StoreInfoRepository
import com.oaknroast.frontend.ui.components.admin.SuccessDialog
import com.oaknroast.frontend.ui.components.admin.dataManagement.storeInfo.StoreInfoEditorDialog
import com.oaknroast.frontend.ui.components.admin.dataManagement.storeInfo.StoreInfoManagementCard
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.viewmodel.storeInfo.StoreInfoManagementViewModel
import com.oaknroast.frontend.viewmodel.storeInfo.StoreInfoManagementViewModelFactory

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@Composable
fun StoreInfoManagementScreen(
    storeInfoRepository: StoreInfoRepository,
    onBackClick: (() -> Unit)? = null
) {
    val viewModel: StoreInfoManagementViewModel = viewModel(
        factory = StoreInfoManagementViewModelFactory(storeInfoRepository)
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var editingItem by remember { mutableStateOf<StoreInfoDTO?>(null) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var successDialogMessage by remember { mutableStateOf("") }
    var isRefreshing by remember { mutableStateOf(false) }

    val pullRefreshState = rememberPullRefreshState(
        refreshing = isRefreshing,
        onRefresh = {
            isRefreshing = true
            viewModel.loadStoreInfo()
        }
    )

    LaunchedEffect(uiState.isLoading) {
        if (!uiState.isLoading) {
            isRefreshing = false
        }
    }

    HandleBackPress(onBack = onBackClick)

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
                TitleText(text = "Store Management")
                Spacer(modifier = Modifier.height(8.dp))

                when {
                    uiState.isLoading && !isRefreshing && uiState.storeInfo == null -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }

                    uiState.storeInfo == null -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.TopStart
                        ) {
                            SubtitleText(text = "No store info found")
                        }
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 24.dp)
                        ) {
                            items(listOfNotNull(uiState.storeInfo), key = { it.id ?: 0L }) { item ->
                                StoreInfoManagementCard(
                                    item = item,
                                    onEditClick = {
                                        viewModel.clearMessages()
                                        editingItem = item
                                    },
                                    onForceCloseClick = {
                                        item.id?.let(viewModel::forceCloseStore)
                                    },
                                    onForceOpenClick = {
                                        item.id?.let(viewModel::forceOpenStore)
                                    },
                                    onClearOverrideClick = {
                                        item.id?.let(viewModel::clearStoreOverride)
                                    }
                                )
                                Spacer(modifier = Modifier.height(8.dp))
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
    }

    editingItem?.let { item ->
        StoreInfoEditorDialog(
            title = "Edit Store Info",
            confirmText = "Save",
            initialAddress = item.address.orEmpty(),
            initialOpeningHours = item.openingHours.orEmpty(),
            initialCashbackRate = item.cashbackRate.toPlainString(),
            initialPhoneNumber = item.phoneNumber.orEmpty(),
            initialEmailAddress = item.emailAddress.orEmpty(),
            isSaving = uiState.isSaving,
            errorMessage = uiState.errorMessage,
            onDismiss = {
                editingItem = null
                viewModel.clearMessages()
            },
            onConfirm = { address, openingHours, cashbackRate, phoneNumber, emailAddress ->
                val updateDto = StoreInfoUpdateDTO(
                    id = item.id,
                    name = item.name,
                    address = address,
                    openingHours = openingHours,
                    cashbackRate = cashbackRate.toBigDecimalOrNull(),
                    phoneNumber = phoneNumber,
                    emailAddress = emailAddress
                )

                item.id?.let { id ->
                    viewModel.updateStoreInfo(id, updateDto)
                }
            }
        )
    }

    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let { message ->
            editingItem = null
            successDialogMessage = message
            showSuccessDialog = true
        }
    }

    if (showSuccessDialog) {
        SuccessDialog(
            title = "Store Updated",
            message = successDialogMessage,
            onDismiss = {
                showSuccessDialog = false
                viewModel.clearMessages()
            }
        )
    }
}