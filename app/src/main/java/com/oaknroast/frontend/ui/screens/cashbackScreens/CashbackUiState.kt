package com.oaknroast.frontend.ui.screens.cashbackScreens

import com.oaknroast.frontend.model.CashbackDTOs.response.CashbackAccountResponse
import com.oaknroast.frontend.model.CashbackDTOs.response.CashbackTransactionResponse

sealed interface CashbackUiState {
    data object Idle : CashbackUiState
    data object Loading : CashbackUiState

    data class Success(
        val account: CashbackAccountResponse,
        val transactions: List<CashbackTransactionResponse>,
        val qrCodeBytes: ByteArray?,
        val isRefreshing: Boolean = false
    ) : CashbackUiState

    data class Error(val message: String) : CashbackUiState
}