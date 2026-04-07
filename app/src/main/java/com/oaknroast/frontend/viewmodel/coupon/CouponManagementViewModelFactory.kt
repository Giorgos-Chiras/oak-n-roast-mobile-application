package com.oaknroast.frontend.viewmodel.coupon

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.oaknroast.frontend.repository.CouponRepository
import com.oaknroast.frontend.repository.UserRepository


class CouponsManagementViewModelFactory(
    private val couponRepository: CouponRepository,
    private val userRepository: UserRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CouponsManagementViewModel::class.java)) {
            return CouponsManagementViewModel(couponRepository, userRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}