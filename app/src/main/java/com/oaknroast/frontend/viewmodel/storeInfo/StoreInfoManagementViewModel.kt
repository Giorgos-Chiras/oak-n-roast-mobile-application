package com.oaknroast.frontend.viewmodel.storeInfo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oaknroast.frontend.model.StoreInfoDTOs.StoreInfoUpdateDTO
import com.oaknroast.frontend.repository.StoreInfoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class StoreInfoManagementViewModel(
    private val repository: StoreInfoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StoreInfoManagementUiState())
    val uiState: StateFlow<StoreInfoManagementUiState> = _uiState.asStateFlow()

    init {
        loadStoreInfo()
    }

    fun loadStoreInfo() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            repository.getStoreInfo()
                .onSuccess { store ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        storeInfo = store
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Failed to load store info."
                    )
                }
        }
    }

    fun updateStoreInfo(
        id: Long,
        dto: StoreInfoUpdateDTO
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null,
                successMessage = null
            )

            repository.updateStoreInfo(id, dto)
                .onSuccess { updated ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        storeInfo = updated,
                        successMessage = "Store information updated successfully."
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = error.message ?: "Failed to update store info."
                    )
                }
        }
    }

    fun toggleStoreClosed(id: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null,
                successMessage = null
            )

            repository.toggleStoreClosed(id)
                .onSuccess { updated ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        storeInfo = updated,
                        successMessage = if (updated.isClosed) {
                            "Store is now closed."
                        } else {
                            "Store is now open."
                        }
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = error.message ?: "Failed to update store status."
                    )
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
