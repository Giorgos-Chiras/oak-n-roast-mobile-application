package com.oaknroast.frontend.viewmodel.customization


import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.oaknroast.frontend.repository.CustomizationRepository

class CustomizationsManagementViewModelFactory(
    private val repository: CustomizationRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CustomizationsManagementViewModel::class.java)) {
            return CustomizationsManagementViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}