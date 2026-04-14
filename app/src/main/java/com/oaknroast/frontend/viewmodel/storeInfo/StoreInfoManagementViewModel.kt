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

    private val _uiState = MutableStateFlow(StoreInfoManagementUiState(isLoading = true))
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
                .onSuccess { storeInfo ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        storeInfo = storeInfo,
                        errorMessage = null
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Failed to load store information."
                    )
                }
        }
    }

    fun updateStoreInfo(id: Long, dto: StoreInfoUpdateDTO) {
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
                        errorMessage = error.message ?: "Failed to update store information."
                    )
                }
        }
    }

    fun forceCloseStore(id: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null,
                successMessage = null
            )

            repository.forceCloseStore(id)
                .onSuccess { updated ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        storeInfo = updated,
                        successMessage = "Store forced closed until next day."
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = error.message ?: "Failed to force close store."
                    )
                }
        }
    }

    fun forceOpenStore(id: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null,
                successMessage = null
            )

            repository.forceOpenStore(id)
                .onSuccess { updated ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        storeInfo = updated,
                        successMessage = "Store forced open until closing time."
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = error.message ?: "Failed to force open store."
                    )
                }
        }
    }

    fun clearStoreOverride(id: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null,
                successMessage = null
            )

            repository.clearStoreOverride(id)
                .onSuccess { updated ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        storeInfo = updated,
                        successMessage = "Store set back to automatic schedule."
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = error.message ?: "Failed to clear store override."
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
