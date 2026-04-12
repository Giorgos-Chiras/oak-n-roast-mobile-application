package com.oaknroast.frontend.viewmodel.storeInfo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.oaknroast.frontend.repository.StoreInfoRepository

class StoreInfoManagementViewModelFactory(
    private val repository: StoreInfoRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StoreInfoManagementViewModel::class.java)) {
            return StoreInfoManagementViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}