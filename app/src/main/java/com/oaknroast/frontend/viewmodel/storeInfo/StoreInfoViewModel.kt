package com.oaknroast.frontend.viewmodel.storeInfo


import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.oaknroast.frontend.repository.StoreInfoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class StoreInfoViewModel(
    private val repository: StoreInfoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<StoreInfoUiState>(StoreInfoUiState.Loading)
    val uiState: StateFlow<StoreInfoUiState> = _uiState.asStateFlow()

    init {
        loadStoreInfo()
    }

    fun loadStoreInfo() {
        viewModelScope.launch {
            _uiState.value = StoreInfoUiState.Loading

            repository.getStoreInfo()
                .onSuccess { storeInfo ->
                    _uiState.value = StoreInfoUiState.Success(storeInfo)
                }
                .onFailure { error ->
                    _uiState.value = StoreInfoUiState.Error(
                        error.message ?: "Failed to load store information."
                    )
                }
        }
    }
}
