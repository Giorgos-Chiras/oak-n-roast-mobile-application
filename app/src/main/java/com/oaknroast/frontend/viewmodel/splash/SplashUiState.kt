package com.oaknroast.frontend.viewmodel.splash

sealed interface SplashUiState {
    data object Loading : SplashUiState
    data object Ready : SplashUiState
    data object Idle : SplashUiState

    data class Error(val message: String) : SplashUiState
}