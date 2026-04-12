package com.oaknroast.frontend.viewmodel.Analytics


import android.content.Context
import android.view.View
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oaknroast.frontend.reports.AnalyticsPdfReportGenerator
import com.oaknroast.frontend.repository.AdminAnalyticsRepository
import com.oaknroast.frontend.repository.UserRepository
import com.oaknroast.frontend.ui.components.dropdown.CountryCode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class AnalyticsViewModel(
    private val analyticsRepository: AdminAnalyticsRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AnalyticsUiState())
    val uiState: StateFlow<AnalyticsUiState> = _uiState.asStateFlow()

    fun onPhoneNumberChange(value: String) {
        _uiState.value = _uiState.value.copy(phoneNumber = value.filter(Char::isDigit))
    }

    fun onCountryChange(country: CountryCode) {
        _uiState.value = _uiState.value.copy(selectedCountry = country)
    }

    fun dismissError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    fun dismissReportMessage() {
        _uiState.value = _uiState.value.copy(reportMessage = null)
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
        val fullPhone = _uiState.value.selectedCountry.dialCode + phone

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
                    val matchedUser = users.firstOrNull { it.phoneNumber == fullPhone }

                    if (matchedUser?.id == null) {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = "User does not exist."
                        )
                        return@launch
                    }

                    analyticsRepository.getUserAnalytics(matchedUser.id!!)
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
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Unable to find user."
                    )
                }
        }
    }

    fun createReport(
        context: Context,
        sourceView: View,
        onReportReadyToOpen: (String) -> Unit
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isCreatingReport = true,
                errorMessage = null,
                reportMessage = null
            )

            try {
                // View operations must be on Main
                val bitmap = withContext(Dispatchers.Main) {
                    AnalyticsPdfReportGenerator.captureReportBitmap(sourceView)
                }

                // Heavy PDF writing off Main
                val result = withContext(Dispatchers.Default) {
                    AnalyticsPdfReportGenerator.writePdfFromBitmap(
                        context = context,
                        fullBitmap = bitmap
                    )
                }

                result.fold(
                    onSuccess = { file: File ->
                        _uiState.value = _uiState.value.copy(
                            isCreatingReport = false,
                            reportMessage = "Report saved successfully."
                        )
                        onReportReadyToOpen(file.absolutePath)
                    },
                    onFailure = { error: Throwable ->
                        _uiState.value = _uiState.value.copy(
                            isCreatingReport = false,
                            errorMessage = error.message ?: "Failed to create report."
                        )
                    }
                )
            } catch (error: Throwable) {
                _uiState.value = _uiState.value.copy(
                    isCreatingReport = false,
                    errorMessage = error.message ?: "Failed to create report."
                )
            }
        }
    }
}