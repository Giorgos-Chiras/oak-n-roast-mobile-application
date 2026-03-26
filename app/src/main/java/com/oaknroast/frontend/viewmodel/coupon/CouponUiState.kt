package com.oaknroast.frontend.viewmodel.coupon

import com.oaknroast.frontend.model.CouponDTOs.DTO.CouponDTO
import com.oaknroast.frontend.model.CouponDTOs.DTO.UserCouponDTO


sealed interface CouponUiState {
    data object Idle : CouponUiState
    data object Loading : CouponUiState
    data class Success(
        val userCoupons: List<UserCouponDTO>,
        val allCoupons: List<CouponDTO>
    ) : CouponUiState
    data class Error(val message: String) : CouponUiState
}