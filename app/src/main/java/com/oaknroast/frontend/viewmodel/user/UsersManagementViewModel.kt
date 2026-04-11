package com.oaknroast.frontend.viewmodel.user

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oaknroast.frontend.model.AccountStatus
import com.oaknroast.frontend.model.AuthDTOs.UserRole
import com.oaknroast.frontend.model.UserDTOs.UpdateUserRequest
import com.oaknroast.frontend.model.UserDTOs.UserResponse
import com.oaknroast.frontend.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UsersManagementViewModel(
    private val repository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(UsersManagementUiState())
    val uiState: StateFlow<UsersManagementUiState> = _uiState.asStateFlow()

    init {
        loadUsers()
    }

    fun loadUsers() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            repository.getAllUsers()
                .onSuccess { users ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        users = users
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Failed to load users"
                    )
                }
        }
    }

    fun updateSearchPhoneQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchPhoneQuery = query)
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            successMessage = null
        )
    }

    fun searchUserByPhoneNumber(phoneNumber: String) {
        if (phoneNumber.isBlank()) {
            loadUsers()
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            repository.getUserByPhoneNumber(phoneNumber)
                .onSuccess { user ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        users = listOf(user)
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        users = emptyList(),
                    )
                }
        }
    }

    fun updateUser(
        original: UserResponse,
        fullName: String,
        email: String,
        role: UserRole,
        status: AccountStatus
    ){
        val request = UpdateUserRequest(
            fullName = fullName.trim().ifBlank { original.fullName },
            email = email.trim().ifBlank { original.email },
            role = role,
            status = status
        )

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null,
                successMessage = null
            )

            repository.updateUser(original.id, request)
                .onSuccess { updatedUser ->
                    val updatedUsers = _uiState.value.users.map { user ->
                        if (user.id == updatedUser.id) updatedUser else user
                    }

                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        users = updatedUsers,
                        successMessage = "User updated successfully"
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = error.message ?: "Failed to update user"
                    )
                }
        }
    }

    fun disableUser(userId: Long) {
        val currentUsers = _uiState.value.users

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null,
                successMessage = null
            )

            repository.disableUser(userId)
                .onSuccess { disabledUser ->
                    val updatedUsers = currentUsers.map { user ->
                        if (user.id == disabledUser.id) disabledUser else user
                    }

                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        users = updatedUsers,
                        successMessage = "User disabled successfully"
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = error.message ?: "Failed to disable user"
                    )
                }
        }
    }
}