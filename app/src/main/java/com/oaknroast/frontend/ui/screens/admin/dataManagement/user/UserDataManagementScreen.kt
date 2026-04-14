package com.oaknroast.frontend.ui.screens.admin.dataManagement.user

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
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
import com.oaknroast.frontend.model.AccountStatus
import com.oaknroast.frontend.model.AuthDTOs.UserRole
import com.oaknroast.frontend.model.UserDTOs.UserResponse
import com.oaknroast.frontend.repository.UserRepository
import com.oaknroast.frontend.ui.components.admin.SuccessDialog
import com.oaknroast.frontend.ui.components.admin.dataManagement.user.UserEditorDialog
import com.oaknroast.frontend.ui.components.admin.dataManagement.user.UserManagementCard
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.text.NumberTextField
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.viewmodel.user.UsersManagementViewModel
import com.oaknroast.frontend.viewmodel.user.UsersManagementViewModelFactory

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@Composable
fun UsersDataManagementScreen(
    repository: UserRepository,
    onBackClick: (() -> Unit)? = null
) {
    val viewModel: UsersManagementViewModel = viewModel(
        factory = UsersManagementViewModelFactory(repository)
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var editingUser by remember { mutableStateOf<UserResponse?>(null) }
    var disablingUser by remember { mutableStateOf<UserResponse?>(null) }

    var showSuccessDialog by remember { mutableStateOf(false) }
    var successDialogTitle by remember { mutableStateOf("") }
    var successDialogMessage by remember { mutableStateOf("") }

    var isRefreshing by remember { mutableStateOf(false) }

    val pullRefreshState = rememberPullRefreshState(
        refreshing = isRefreshing,
        onRefresh = {
            isRefreshing = true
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
                TitleText(text = "Users Management")
                Spacer(modifier = Modifier.height(8.dp))

                NumberTextField(
                    value = uiState.searchPhoneQuery,
                    onValueChange = viewModel::updateSearchPhoneQuery,
                    label = "Search by phone number",
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PrimaryButton(
                        text = "Search",
                        onClick = {
                            viewModel.clearMessages()
                            viewModel.searchUserByPhoneNumber(uiState.searchPhoneQuery)
                        },
                        modifier = Modifier.weight(1f)
                    )

                    SecondaryButton(
                        text = "Show All",
                        onClick = {
                            viewModel.clearMessages()
                            viewModel.updateSearchPhoneQuery("")
                            viewModel.loadUsers()
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                uiState.errorMessage?.let {
                    Text(
                        text = it,
                        color = Color(0xFFC62828),
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFFFEBEE), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                when {
                    uiState.isLoading && !isRefreshing && uiState.users.isEmpty() -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }

                    uiState.users.isEmpty() -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.TopStart
                        ) {
                            SubtitleText(text = "No users found")
                        }
                    }

                    else -> {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(
                                items = uiState.users,
                                key = { it.id }
                            ) { user ->
                                UserManagementCard(
                                    user = user,
                                    onEditClick = {
                                        viewModel.clearMessages()
                                        editingUser = user
                                    },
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
    }

    editingUser?.let { user ->
        UserEditorDialog(
            title = "Edit User",
            confirmText = "Save",
            initialFullName = user.fullName,
            initialEmail = user.email,
            initialRole = user.role,
            initialStatus = user.status,
            availableRoles = UserRole.entries.map { it.name },
            availableStatuses = AccountStatus.entries.map { it.name },
            isSaving = uiState.isSaving,
            errorMessage = uiState.errorMessage,
            onDismiss = { editingUser = null },
            onConfirm = { fullName, email, role, status ->
                viewModel.updateUser(
                    original = user,
                    fullName = fullName,
                    email = email,
                    role = UserRole.valueOf(role),
                    status = AccountStatus.valueOf(status)
                )
            }
        )
    }

    disablingUser?.let { user ->
        AlertDialog(
            onDismissRequest = { disablingUser = null },
            containerColor = Color.White,
            title = { Text("Disable User") },
            text = { Text("Are you sure you want to disable ${user.fullName}?") },
            confirmButton = {
                PrimaryButton(
                    text = "Disable",
                    onClick = {
                        viewModel.disableUser(user.id)
                        disablingUser = null
                    }
                )
            },
            dismissButton = {
                SecondaryButton(
                    text = "Cancel",
                    onClick = { disablingUser = null }
                )
            }
        )
    }

    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let { message ->
            editingUser = null
            disablingUser = null

            successDialogTitle = when {
                message.contains("updated", ignoreCase = true) -> "User Updated"
                message.contains("disabled", ignoreCase = true) -> "User Disabled"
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
}