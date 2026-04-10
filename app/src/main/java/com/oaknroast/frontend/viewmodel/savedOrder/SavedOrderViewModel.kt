package com.oaknroast.frontend.viewmodel.savedOrder

import OrderDTO
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oaknroast.frontend.model.SavedOrderDTOs.CreateSavedOrderRequest
import com.oaknroast.frontend.repository.SavedOrderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class SavedOrdersViewModel(
    private val repository: SavedOrderRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SavedOrdersUiState())
    val uiState: StateFlow<SavedOrdersUiState> = _uiState.asStateFlow()

    fun loadSavedOrders(userId: Long? = null) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            repository.getSavedOrders(userId)
                .onSuccess { savedOrders ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        savedOrders = savedOrders,
                        errorMessage = null
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Failed to load saved orders."
                    )
                }
        }
    }

    fun saveOrder(
        orderId: Long,
        name: String,
        userId: Long? = null,
        onSaved: (() -> Unit)? = null
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null,
                successMessage = null
            )

            repository.createSavedOrder(
                CreateSavedOrderRequest(
                    orderId = orderId,
                    name = name
                )
            ).onSuccess {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    successMessage = "Order saved successfully."
                )
                onSaved?.invoke()
                loadSavedOrders(userId)
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = error.message ?: "Failed to save order."
                )
            }
        }
    }

    fun deleteSavedOrder(
        savedOrderId: Long,
        userId: Long? = null
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isDeleting = true,
                errorMessage = null,
                successMessage = null
            )

            repository.deleteSavedOrder(savedOrderId)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        isDeleting = false,
                        successMessage = "Saved order deleted."
                    )
                    loadSavedOrders(userId)
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isDeleting = false,
                        errorMessage = error.message ?: "Failed to delete saved order."
                    )
                }
        }
    }

    fun reorderSavedOrder(
        savedOrderId: Long,
        pickupTime: LocalDateTime? = null,
        onSuccess: (OrderDTO) -> Unit
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isReordering = true,
                errorMessage = null,
                successMessage = null
            )

            repository.reorderSavedOrder(savedOrderId, pickupTime)
                .onSuccess { order ->
                    _uiState.value = _uiState.value.copy(
                        isReordering = false,
                        successMessage = "Order reordered successfully."
                    )
                    onSuccess(order)
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isReordering = false,
                        errorMessage = error.message ?: "Failed to reorder saved order."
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