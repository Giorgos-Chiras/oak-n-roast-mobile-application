package com.oaknroast.frontend.viewmodel.coupon

import com.oaknroast.frontend.model.CouponDTOs.DTO.CouponDTO


data class CouponsManagementUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val items: List<CouponDTO> = emptyList(),
    val searchQuery: String = "",
    val errorMessage: String? = null,
    val successMessage: String? = null
)