package com.oaknroast.frontend.viewmodel.Backup

import com.oaknroast.frontend.model.BackupDTOs.BackupResponseDTO


data class BackupUiState(
    val backups: List<BackupResponseDTO> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isCreating: Boolean = false,
    val isRestoring: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)