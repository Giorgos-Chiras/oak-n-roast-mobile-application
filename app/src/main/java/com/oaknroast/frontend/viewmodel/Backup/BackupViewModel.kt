package com.oaknroast.frontend.viewmodel.Backup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oaknroast.frontend.model.BackupDTOs.RestoreStatus
import com.oaknroast.frontend.repository.BackupRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch


class BackupViewModel(
    private val repository: BackupRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BackupUiState())
    val uiState: StateFlow<BackupUiState> = _uiState.asStateFlow()

    private var restorePollingJob: Job? = null

    init {
        loadBackups()
    }

    fun loadBackups(refreshing: Boolean = false) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = !refreshing,
                isRefreshing = refreshing,
                errorMessage = null
            )

            repository.getAllBackups()
                .onSuccess { backups ->
                    _uiState.value = _uiState.value.copy(
                        backups = backups,
                        isLoading = false,
                        isRefreshing = false
                    )
                }
                .onFailure { throwable ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = throwable.message ?: "Failed to load backups"
                    )
                }
        }
    }

    fun createManualBackup() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isCreating = true,
                errorMessage = null,
                successMessage = null
            )

            repository.createManualBackup()
                .onSuccess { createdBackup ->
                    _uiState.value = _uiState.value.copy(
                        backups = listOf(createdBackup) + _uiState.value.backups,
                        isCreating = false,
                        successMessage = "Backup created successfully."
                    )
                }
                .onFailure { throwable ->
                    _uiState.value = _uiState.value.copy(
                        isCreating = false,
                        errorMessage = throwable.message ?: "Failed to create backup"
                    )
                }
        }
    }

    fun restoreBackup(backupId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isRestoring = true,
                restoreStatus = RestoreStatus.RUNNING,
                restoreStatusMessage = "Starting restore...",
                errorMessage = null,
                successMessage = null
            )

            repository.restoreBackup(backupId)
                .onSuccess { result ->
                    _uiState.value = _uiState.value.copy(
                        isRestoring = true,
                        restoreStatus = RestoreStatus.RUNNING,
                        restoreStatusMessage = result.message ?: "Restore in progress",
                        successMessage = "Restore started. The system may be unavailable."
                    )
                    startRestoreStatusPolling()
                }
                .onFailure { throwable ->
                    _uiState.value = _uiState.value.copy(
                        isRestoring = false,
                        restoreStatus = RestoreStatus.FAILED,
                        restoreStatusMessage = null,
                        errorMessage = throwable.message ?: "Failed to restore backup"
                    )
                }
        }
    }

    private fun startRestoreStatusPolling() {
        restorePollingJob?.cancel()

        restorePollingJob = viewModelScope.launch {
            while (isActive) {
                delay(2000)

                repository.getRestoreStatus()
                    .onSuccess { status ->
                        when (status.status) {
                            RestoreStatus.RUNNING -> {
                                _uiState.value = _uiState.value.copy(
                                    isRestoring = true,
                                    restoreStatus = RestoreStatus.RUNNING,
                                    restoreStatusMessage = status.message
                                )
                            }

                            RestoreStatus.SUCCESS -> {
                                _uiState.value = _uiState.value.copy(
                                    isRestoring = false,
                                    restoreStatus = RestoreStatus.SUCCESS,
                                    restoreStatusMessage = status.message,
                                    successMessage = "Restore completed"
                                )
                                return@launch
                            }

                            RestoreStatus.FAILED -> {
                                _uiState.value = _uiState.value.copy(
                                    isRestoring = false,
                                    restoreStatus = RestoreStatus.FAILED,
                                    restoreStatusMessage = null,
                                    errorMessage = status.message ?: "Restore failed"
                                )
                                return@launch
                            }

                            RestoreStatus.IDLE -> {
                                _uiState.value = _uiState.value.copy(
                                    isRestoring = false,
                                    restoreStatus = RestoreStatus.IDLE
                                )
                                return@launch
                            }
                        }
                    }
                    .onFailure {
                        _uiState.value = _uiState.value.copy(
                            isRestoring = false,
                            restoreStatus = RestoreStatus.FAILED,
                            errorMessage = "Failed to get restore status"
                        )
                        return@launch
                    }
            }
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            successMessage = null
        )
    }
}