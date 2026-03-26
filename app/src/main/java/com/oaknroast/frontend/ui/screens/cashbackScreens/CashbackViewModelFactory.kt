package com.oaknroast.frontend.ui.screens.cashbackScreens

import com.oaknroast.frontend.repository.CashbackRepository
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class CashbackViewModelFactory(
    private val repository: CashbackRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CashbackViewModel::class.java)) {
            return CashbackViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}