package com.oaknroast.frontend.ui.screens

import OakHeader
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.AccountSettings.AccountInfoCard
import com.oaknroast.frontend.ui.components.AccountSettings.DeleteAccountDialog
import com.oaknroast.frontend.ui.components.AccountSettings.EditProfileDialog
import com.oaknroast.frontend.ui.components.AccountSettings.LogoutDialog
import com.oaknroast.frontend.ui.components.AccountSettingsOptionButton
import com.oaknroast.frontend.ui.components.admin.SuccessDialog
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.viewmodel.user.AccountSettingsViewModel

@Composable
fun AccountSettingsScreen(
    viewModel: AccountSettingsViewModel,
    onBackClick: () -> Unit,
    onLogout: () -> Unit,
    onAccountDeleted: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showUpdateSuccessDialog by remember { mutableStateOf(false) }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        OakHeader()

        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return
        }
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

                Spacer(modifier = Modifier.height(24.dp))
            }

            uiState.errorMessage?.let {
                BodyText(
                    text = it,
                    color = Color(0xFFD32F2F)
                )
                Spacer(modifier = Modifier.height(12.dp))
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

    LaunchedEffect(uiState.isSaving, uiState.successMessage) {
        if (!uiState.isSaving && uiState.successMessage == "Profile updated successfully.") {
            showEditDialog = false
        }
    }

    LaunchedEffect(uiState.isDeleting, uiState.successMessage) {
        if (!uiState.isDeleting && uiState.successMessage?.contains("scheduled for deletion", ignoreCase = true) == true) {
            showDeleteDialog = false
        }
    }

    LaunchedEffect(uiState.accountDeleted) {
        if (uiState.accountDeleted) {
            onAccountDeleted()
        }
    }

    LaunchedEffect(uiState.isSaving, uiState.successMessage) {
        if (!uiState.isSaving && uiState.successMessage == "Profile updated successfully.") {
            showEditDialog = false
            showUpdateSuccessDialog = true
        }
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
}