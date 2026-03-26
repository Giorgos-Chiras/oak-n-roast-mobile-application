package com.oaknroast.frontend.viewmodel.coupon


import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.oaknroast.frontend.repository.CouponRepository

class CouponViewModelFactory(
    private val repository: CouponRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CouponViewModel::class.java)) {
            return CouponViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}