package com.oaknroast.frontend.ui.screens.cashbackScreens

import com.oaknroast.frontend.repository.CashbackRepository

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CashbackViewModel(
    private val repository: CashbackRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<CashbackUiState>(CashbackUiState.Idle)
    val uiState: StateFlow<CashbackUiState> = _uiState.asStateFlow()

    fun loadCashbackData(userId: Long) {
        _uiState.value = CashbackUiState.Loading

        viewModelScope.launch {
            val accountResult = repository.getCashbackAccount(userId)
            val transactionsResult = repository.getCashbackTransactions(userId)
            val qrResult = repository.getCashbackQr(userId)

            accountResult
                .onSuccess { account ->
                    val transactions = transactionsResult.getOrElse { emptyList() }
                    val qrBytes = qrResult.getOrNull()

                    _uiState.value = CashbackUiState.Success(
                        account = account,
                        transactions = transactions,
                        qrCodeBytes = qrBytes
                    )
                }
                .onFailure { error ->
                    _uiState.value = CashbackUiState.Error(
                        error.message ?: "Failed to load cashback"
                    )
                }
        }
    }

    fun refresh(userId: Long) {
        loadCashbackData(userId)
    }
}