package com.oaknroast.frontend.viewmodel.Backup

import com.oaknroast.frontend.model.BackupDTOs.BackupResponseDTO
import com.oaknroast.frontend.model.BackupDTOs.RestoreStatus


data class BackupUiState(
    val backups: List<BackupResponseDTO> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isCreating: Boolean = false,
    val isRestoring: Boolean = false,
    val restoreStatus: RestoreStatus = RestoreStatus.IDLE,
    val restoreStatusMessage: String? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)