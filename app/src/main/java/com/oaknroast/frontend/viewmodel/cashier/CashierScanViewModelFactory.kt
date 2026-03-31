package com.oaknroast.frontend.viewmodel.cashier

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.oaknroast.frontend.repository.CashbackRepository
import com.oaknroast.frontend.repository.CouponRepository


class CashierScanViewModelFactory(
    private val cashbackRepository: CashbackRepository,
    private val couponRepository: CouponRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CashierScanViewModel::class.java)) {
            return CashierScanViewModel(cashbackRepository, couponRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}