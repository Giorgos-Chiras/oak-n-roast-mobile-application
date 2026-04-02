package com.oaknroast.frontend.viewmodel.cashier

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oaknroast.frontend.model.CashbackDTOs.request.CashbackLookupByPhoneRequestDTO
import com.oaknroast.frontend.model.CashbackDTOs.request.CashbackLookupByQrRequest
import com.oaknroast.frontend.model.CouponDTOs.CouponLookupByQrRequest
import com.oaknroast.frontend.repository.CashbackRepository
import com.oaknroast.frontend.repository.CouponRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CashierScanViewModel(
    private val cashbackRepository: CashbackRepository,
    private val couponRepository: CouponRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<CashierScanUiState>(CashierScanUiState.Idle)
    val uiState: StateFlow<CashierScanUiState> = _uiState.asStateFlow()

    fun lookupCustomerByPhone(phoneNumber: String) {
        _uiState.value = CashierScanUiState.Loading

        viewModelScope.launch {
            val result = cashbackRepository.lookupCustomerByPhone(
                CashbackLookupByPhoneRequestDTO(phoneNumber = phoneNumber)
            )

            result
                .onSuccess { response ->
                    _uiState.value = CashierScanUiState.CashbackFound(response)
                }
                .onFailure { error ->
                    _uiState.value = CashierScanUiState.Error(
                        "No user found for phone number $phoneNumber",
                    )
                }
        }
    }

    fun lookupCashbackByQr(rawQrData: String) {
        _uiState.value = CashierScanUiState.Loading

        viewModelScope.launch {
            val result = cashbackRepository.lookupCustomerByQr(
                CashbackLookupByQrRequest(qrCodeData = rawQrData)
            )

            result
                .onSuccess { response ->
                    _uiState.value = CashierScanUiState.CashbackFound(response)
                }
                .onFailure { error ->
                    _uiState.value = CashierScanUiState.Error(
                        error.message ?: "Failed to lookup cashback QR"
                    )
                }
        }
    }

    fun lookupCouponByQr(rawQrData: String) {
        _uiState.value = CashierScanUiState.Loading

        viewModelScope.launch {
            val result = couponRepository.lookupCouponByQr(
                CouponLookupByQrRequest(qrCodeData = rawQrData)
            )

            result
                .onSuccess { response ->
                    _uiState.value = CashierScanUiState.CouponFound(response)
                }
                .onFailure { error ->
                    _uiState.value = CashierScanUiState.Error(
                        error.message ?: "Failed to lookup coupon QR"
                    )
                }
        }
    }

    fun showCouponRedemptionDescription() {
        val current = _uiState.value
        if (current is CashierScanUiState.CouponFound) {
            _uiState.value = current.copy(showRedemptionDescription = true)
        }
    }

    fun dismissCouponFlow() {
        _uiState.value = CashierScanUiState.Idle
    }

    fun clearState() {
        _uiState.value = CashierScanUiState.Idle
    }
}