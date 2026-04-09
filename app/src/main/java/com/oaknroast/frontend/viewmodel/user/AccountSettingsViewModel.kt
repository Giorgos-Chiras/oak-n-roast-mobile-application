package com.oaknroast.frontend.viewmodel.user

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oaknroast.frontend.model.AuthDTOs.UserDto
import com.oaknroast.frontend.model.UserDTOs.UpdateCurrentUserRequest
import com.oaknroast.frontend.model.UserDTOs.UserResponse
import com.oaknroast.frontend.repository.AuthRepository
import com.oaknroast.frontend.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AccountSettingsViewModel(
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AccountSettingsUiState(isLoading = true)
    )
    val uiState: StateFlow<AccountSettingsUiState> = _uiState.asStateFlow()

    init {
        loadCurrentUser()
    }

    fun loadCurrentUser() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                successMessage = null
            )

            authRepository.getCurrentUser()
                .onSuccess { userDto ->
                    _uiState.value = _uiState.value.copy(
                        user = userDto.toUserResponse(),
                        isLoading = false
                    )
                }
                .onFailure {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Failed to load account information."
                    )
                }
        }
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            successMessage = null
        )
    }

    fun updateProfile(fullName: String, email: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null,
                successMessage = null
            )

            userRepository.updateMe(
                UpdateCurrentUserRequest(
                    fullName = fullName.trim(),
                    email = email.trim()
                )
            ).onSuccess { updatedUser ->
                _uiState.value = _uiState.value.copy(
                    user = updatedUser,
                    isSaving = false,
                    successMessage = "Profile updated successfully."
                )
            }.onFailure {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = "Failed to update profile."
                )
            }
        }
    }

    fun deleteAccount() {
        val currentUser = _uiState.value.user ?: run {
            _uiState.value = _uiState.value.copy(
                errorMessage = "User information is missing."
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isDeleting = true,
                errorMessage = null,
                successMessage = null,
                accountDeleted = false
            )

            userRepository.disableUser(currentUser.id)
                .onSuccess { disabledUser ->
                    _uiState.value = _uiState.value.copy(
                        user = disabledUser,
                        isDeleting = false,
                        accountDeleted = true,
                        successMessage = "Your account has been disabled and scheduled for permanent deletion after 14 days."
                    )
                }
                .onFailure {
                    _uiState.value = _uiState.value.copy(
                        isDeleting = false,
                        errorMessage = "Failed to delete account."
                    )
                }
        }
    }

    private fun UserDto.toUserResponse(): UserResponse {
        return UserResponse(
            id = id,
            fullName = fullName,
            email = email,
            phoneNumber = phoneNumber,
            role = role,
            status = status
        )
    }
}