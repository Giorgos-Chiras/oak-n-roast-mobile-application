package com.oaknroast.frontend.viewmodel.storeInfo

import com.oaknroast.frontend.model.StoreInfoDTOs.StoreInfoDTO

sealed interface StoreInfoUiState {
    data object Loading : StoreInfoUiState
    data class Success(val storeInfo: StoreInfoDTO) : StoreInfoUiState
    data class Error(val message: String) : StoreInfoUiState
}