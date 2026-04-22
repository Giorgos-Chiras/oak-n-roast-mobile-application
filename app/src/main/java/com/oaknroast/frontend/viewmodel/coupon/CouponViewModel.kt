package com.oaknroast.frontend.viewmodel.coupon

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oaknroast.frontend.repository.CouponRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CouponViewModel(
    private val repository: CouponRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<CouponUiState>(CouponUiState.Idle)
    val uiState: StateFlow<CouponUiState> = _uiState.asStateFlow()

    private val _selectedCouponQr = MutableStateFlow<ByteArray?>(null)
    val selectedCouponQr: StateFlow<ByteArray?> = _selectedCouponQr.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    fun loadCoupons(userId: Long, redeemed: Boolean? = null) {
        _uiState.value = CouponUiState.Loading
        fetchCoupons(userId, redeemed)
    }

    fun refresh(userId: Long, redeemed: Boolean? = null) {
        viewModelScope.launch {
            _isRefreshing.value = true
            fetchCoupons(userId, redeemed)
            delay(700)
            _isRefreshing.value = false
        }
    }

    private fun fetchCoupons(userId: Long, redeemed: Boolean? = null) {
        viewModelScope.launch {
            val userCouponsResult = repository.getUserCoupons(userId, redeemed)
            val allCouponsResult = repository.getAllCoupons()

            userCouponsResult
                .onSuccess { userCoupons ->
                    allCouponsResult
                        .onSuccess { allCoupons ->
                            _uiState.value = CouponUiState.Success(
                                userCoupons = userCoupons,
                                allCoupons = allCoupons
                            )
                        }
                        .onFailure { error ->
                            _uiState.value = CouponUiState.Error(
                                error.message ?: "Failed to load coupon details"
                            )
                        }
                }
                .onFailure { error ->
                    _uiState.value = CouponUiState.Error(
                        error.message ?: "Failed to load coupons"
                    )
                }
        }
    }

    fun loadCouponQr(userCouponId: Long) {
        viewModelScope.launch {
            repository.getCouponQr(userCouponId)
                .onSuccess { bytes -> _selectedCouponQr.value = bytes }
                .onFailure { _selectedCouponQr.value = null }
        }
    }

    fun clearSelectedCouponQr() {
        _selectedCouponQr.value = null
    }
}