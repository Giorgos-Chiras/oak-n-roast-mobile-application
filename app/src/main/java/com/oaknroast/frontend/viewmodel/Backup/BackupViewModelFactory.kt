package com.oaknroast.frontend.viewmodel.Backup


import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.oaknroast.frontend.repository.BackupRepository


class BackupViewModelFactory(
    private val repository: BackupRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BackupViewModel::class.java)) {
            return BackupViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}