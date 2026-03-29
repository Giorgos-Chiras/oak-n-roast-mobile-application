package com.oaknroast.frontend.ui.screens.cashbackScreens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oaknroast.frontend.repository.CashbackRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope


class CashbackViewModel(
    private val repository: CashbackRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<CashbackUiState>(CashbackUiState.Idle)
    val uiState: StateFlow<CashbackUiState> = _uiState.asStateFlow()

    fun loadCashback(userId: Long) {
        val currentState = _uiState.value

        if (currentState is CashbackUiState.Success) {
            _uiState.value = currentState.copy(isRefreshing = true)
        } else {
            _uiState.value = CashbackUiState.Loading
        }

        viewModelScope.launch {
            supervisorScope {
                val accountDeferred = async { repository.getCashbackAccount(userId) }
                val transactionsDeferred = async { repository.getCashbackTransactions(userId) }
                val qrDeferred = async { repository.getCashbackQr(userId) }

                val accountResult = accountDeferred.await()
                val transactionsResult = transactionsDeferred.await()
                val qrResult = qrDeferred.await()

                accountResult
                    .onSuccess { account ->
                        _uiState.value = CashbackUiState.Success(
                            account = account,
                            transactions = transactionsResult.getOrElse { emptyList() },
                            qrCodeBytes = qrResult.getOrNull(),
                            isRefreshing = false
                        )
                    }
                    .onFailure { error ->
                        _uiState.value =
                            if (currentState is CashbackUiState.Success) {
                                currentState.copy(isRefreshing = false)
                            } else {
                                CashbackUiState.Error(
                                    error.message ?: "Failed to load cashback"
                                )
                            }
                    }
            }
        }
    }

    fun refresh(userId: Long) {
        loadCashback(userId)
    }
}