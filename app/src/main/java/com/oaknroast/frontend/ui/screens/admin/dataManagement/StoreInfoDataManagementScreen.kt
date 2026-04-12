package com.oaknroast.frontend.ui.screens.admin.dataManagement


import OakHeader
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.viewmodel.storeInfo.StoreInfoManagementViewModel
import com.oaknroast.frontend.viewmodel.storeInfo.StoreInfoManagementViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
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

    HandleBackPress(onBack = onBackClick)

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        OakHeader(onBackClick = onBackClick)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            TitleText(text = "Store Management")
            Spacer(modifier = Modifier.height(8.dp))
            SubtitleText(text = "Edit store address, hours, cashback, and availability")

            Spacer(modifier = Modifier.height(20.dp))

            SecondaryButton(
                text = "Refresh",
                onClick = { viewModel.loadStoreInfo() },
                modifier = Modifier.fillMaxWidth()
            )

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
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(listOfNotNull(uiState.storeInfo), key = { it.id ?: 0L }) { item ->
                            StoreInfoManagementCard(
                                item = item,
                                onEditClick = {
                                    viewModel.clearMessages()
                                    editingItem = item
                                },
                                onToggleClosedClick = {
                                    item.id?.let(viewModel::toggleStoreClosed)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    editingItem?.let { item ->
        StoreInfoEditorDialog(
            title = "Edit Store",
            confirmText = "Save",
            initialAddress = item.address ?: "",
            initialOpeningHours = item.openingHours ?: "",
            initialCashbackRate = item.cashbackRate.stripTrailingZeros().toPlainString(),
            isSaving = uiState.isSaving,
            errorMessage = uiState.errorMessage,
            onDismiss = { editingItem = null },
            onConfirm = { address, openingHours, cashbackRate ->
                val updateDto = StoreInfoUpdateDTO(
                    id = item.id,
                    name = item.name,
                    address = address,
                    openingHours = openingHours,
                    cashbackRate = cashbackRate.toBigDecimalOrNull()
                )

                viewModel.updateStoreInfo(
                    id = item.id ?: return@StoreInfoEditorDialog,
                    dto = updateDto
                )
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