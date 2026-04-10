package com.oaknroast.frontend.viewmodel.savedOrder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.oaknroast.frontend.repository.SavedOrderRepository

class SavedOrdersViewModelFactory(
    private val repository: SavedOrderRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SavedOrdersViewModel::class.java)) {
            return SavedOrdersViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}