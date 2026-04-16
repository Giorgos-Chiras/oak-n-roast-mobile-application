package com.oaknroast.frontend.ui.screens.backup


import android.os.Build
import androidx.annotation.RequiresApi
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
import com.oaknroast.frontend.model.BackupDTOs.BackupResponseDTO
import com.oaknroast.frontend.repository.BackupRepository
import com.oaknroast.frontend.ui.components.admin.SuccessDialog
import com.oaknroast.frontend.ui.components.admin.backup.BackupCard
import com.oaknroast.frontend.ui.components.admin.backup.CreateBackupDialog
import com.oaknroast.frontend.ui.components.admin.backup.RestoreBackupDialog
import com.oaknroast.frontend.ui.components.admin.backup.RestoreInProgressCard
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.viewmodel.Backup.BackupViewModel
import com.oaknroast.frontend.viewmodel.Backup.BackupViewModelFactory

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@Composable
fun BackupScreen(
    repository: BackupRepository,
    onBackClick: () -> Unit
) {
    val viewModel: BackupViewModel = viewModel(
        factory = BackupViewModelFactory(repository)
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var showCreateDialog by remember { mutableStateOf(false) }
    var backupToRestore by remember { mutableStateOf<BackupResponseDTO?>(null) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var successDialogMessage by remember { mutableStateOf("") }
    var isRefreshing by remember { mutableStateOf(false) }

    val pullRefreshState = rememberPullRefreshState(
        refreshing = isRefreshing,
        onRefresh = {
            isRefreshing = true
            viewModel.loadBackups(refreshing = true)
        }
    )

    LaunchedEffect(uiState.isRefreshing, uiState.isLoading) {
        if (!uiState.isRefreshing && !uiState.isLoading) {
            isRefreshing = false
        }
    }

    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let { message ->
            showCreateDialog = false
            backupToRestore = null
            successDialogMessage = message
            showSuccessDialog = true
        }
    }

    HandleBackPress(
        onBack = onBackClick
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .pullRefresh(pullRefreshState)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 20.dp)
            ) {
                TitleText(text = "Backups")

                if (uiState.isRestoring) {
                    Spacer(modifier = Modifier.height(14.dp))
                    RestoreInProgressCard(
                        message = uiState.restoreStatusMessage
                    )
                }
            }

            if (uiState.errorMessage != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = uiState.errorMessage ?: "",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(14.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            when {
                uiState.isLoading && !isRefreshing && uiState.backups.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = OakOrange)
                    }
                }

                uiState.backups.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            TitleText(text = "No backups yet")
                            Spacer(modifier = Modifier.height(8.dp))
                            SubtitleText(
                                text = "Tap the + button to create your first backup.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(
                            start = 24.dp,
                            end = 24.dp,
                            top = 4.dp,
                            bottom = 96.dp
                        )
                    ) {
                        items(
                            items = uiState.backups,
                            key = { it.id }
                        ) { backup ->
                            BackupCard(
                                backup = backup,
                                onRestoreClick = {
                                    viewModel.clearMessages()
                                    backupToRestore = backup
                                }
                            )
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
                    contentDescription = "Create backup",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }

    if (showCreateDialog) {
        CreateBackupDialog(
            isCreating = uiState.isCreating,
            errorMessage = uiState.errorMessage,
            onDismiss = { showCreateDialog = false },
            onConfirm = { viewModel.createManualBackup() }
        )
    }

    backupToRestore?.let { backup ->
        RestoreBackupDialog(
            backup = backup,
            isRestoring = uiState.isRestoring,
            onDismiss = { backupToRestore = null },
            onConfirm = { viewModel.restoreBackup(backup.id) }
        )
    }

    if (showSuccessDialog) {
        SuccessDialog(
            title = "Success",
            message = successDialogMessage,
            onDismiss = {
                showSuccessDialog = false
                viewModel.clearMessages()
            }
        )
    }
}