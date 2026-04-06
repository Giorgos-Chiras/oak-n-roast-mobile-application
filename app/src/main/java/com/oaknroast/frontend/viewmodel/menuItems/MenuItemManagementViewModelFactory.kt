package com.oaknroast.frontend.viewmodel.menuItems

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.oaknroast.frontend.repository.MenuItemRepository


class MenuItemsManagementViewModelFactory(
    private val repository: MenuItemRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MenuItemsManagementViewModel::class.java)) {
            return MenuItemsManagementViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}