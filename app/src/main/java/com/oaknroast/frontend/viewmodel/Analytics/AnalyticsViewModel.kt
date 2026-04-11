package com.oaknroast.frontend.viewmodel.Analytics


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oaknroast.frontend.repository.AdminAnalyticsRepository
import com.oaknroast.frontend.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AnalyticsViewModel(
    private val analyticsRepository: AdminAnalyticsRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AnalyticsUiState())
    val uiState: StateFlow<AnalyticsUiState> = _uiState.asStateFlow()

    fun onPhoneNumberChange(value: String) {
        _uiState.value = _uiState.value.copy(phoneNumber = value)
    }

    fun dismissError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    fun hideWidget(widget: AnalyticsWidgetType) {
        _uiState.value = _uiState.value.copy(
            hiddenWidgets = _uiState.value.hiddenWidgets + widget
        )
    }

    fun unhideWidget(widget: AnalyticsWidgetType) {
        _uiState.value = _uiState.value.copy(
            hiddenWidgets = _uiState.value.hiddenWidgets - widget
        )
    }

    fun loadAllAnalytics() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                mode = AnalyticsMode.ALL_USERS,
                userAnalytics = null
            )

            analyticsRepository.getAllAnalytics()
                .onSuccess { analytics ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        mode = AnalyticsMode.ALL_USERS,
                        allAnalytics = analytics,
                        errorMessage = null
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Unable to load analytics."
                    )
                }
        }
    }

    fun loadUserAnalytics() {
        val phone = _uiState.value.phoneNumber.trim()

        if (phone.isBlank()) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Please enter a phone number."
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            userRepository.getAllUsers()
                .onSuccess { users ->
                    val matchedUser = users.firstOrNull { user ->
                        user.phoneNumber.filter { it.isDigit() } == phone.filter { it.isDigit() }
                    }

                    if (matchedUser?.id == null) {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = "User does not exist."
                        )
                        return@launch
                    }

                    fetchUserAnalytics(matchedUser.id!!)
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Unable to find user."
                    )
                }
        }
    }

    private suspend fun fetchUserAnalytics(userId: Long) {
        analyticsRepository.getUserAnalytics(userId)
            .onSuccess { analytics ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    mode = AnalyticsMode.SPECIFIC_USER,
                    userAnalytics = analytics,
                    allAnalytics = null,
                    errorMessage = null
                )
            }
            .onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = error.message ?: "Unable to load user analytics."
                )
            }
    }
}