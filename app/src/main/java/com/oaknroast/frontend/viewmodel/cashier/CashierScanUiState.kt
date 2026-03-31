package com.oaknroast.frontend.viewmodel.cashier

import com.oaknroast.frontend.model.CashbackDTOs.response.CashbackLookupResponse
import com.oaknroast.frontend.model.CouponDTOs.CouponLookupResponse

sealed interface CashierScanUiState {
    data object Idle : CashierScanUiState
    data object Loading : CashierScanUiState

    data class CashbackFound(
        val data: CashbackLookupResponse
    ) : CashierScanUiState

    data class CouponFound(
        val data: CouponLookupResponse,
        val showRedemptionDescription: Boolean = false
    ) : CashierScanUiState

    data class Error(
        val message: String
    ) : CashierScanUiState
}