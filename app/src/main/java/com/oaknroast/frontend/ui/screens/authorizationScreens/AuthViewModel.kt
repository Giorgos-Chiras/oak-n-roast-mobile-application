package com.oaknroast.frontend.ui.screens.authorizationScreens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.messaging.FirebaseMessaging
import com.oaknroast.frontend.model.AuthDTOs.UserDto
import com.oaknroast.frontend.remote.SessionManager
import com.oaknroast.frontend.repository.AuthRepository
import com.oaknroast.frontend.repository.NotificationRepository
import com.oaknroast.frontend.repository.StartupAuthException
import com.oaknroast.frontend.viewmodel.splash.SplashUiState
import kotlinx.coroutines.launch

class AuthViewModel(
    private val repository: AuthRepository,
    private val notificationRepository: NotificationRepository,
    private val sessionManager: SessionManager,
) : ViewModel() {

    var uiState by mutableStateOf<AuthUiState>(AuthUiState.Idle)
        private set

    var currentUser by mutableStateOf<UserDto?>(null)
        private set

    var splashUiState by mutableStateOf<SplashUiState>(SplashUiState.Idle)
        private set

    fun clearState() {
        uiState = AuthUiState.Idle
    }

    fun clearSplashState() {
        splashUiState = SplashUiState.Idle
    }

    fun checkLogin(
        phoneNumber: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            uiState = AuthUiState.Loading

            val result = repository.checkLogin(phoneNumber)

            result.onSuccess {
                uiState = AuthUiState.Idle
                onSuccess()
            }.onFailure {
                uiState = AuthUiState.Error(it.message ?: "Login failed.")
            }
        }
    }

    fun checkRegister(
        fullName: String,
        email: String,
        phoneNumber: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            uiState = AuthUiState.Loading

            val result = repository.checkRegister(
                email = email,
                phoneNumber = phoneNumber
            )

            result.onSuccess {
                uiState = AuthUiState.Idle
                onSuccess()
            }.onFailure {
                uiState = AuthUiState.Error(it.message ?: "Registration failed.")
            }
        }
    }

    fun register(
        firebaseIdToken: String,
        name: String,
        email: String,
        onSuccess: (() -> Unit)? = null
    ) {
        viewModelScope.launch {
            uiState = AuthUiState.Loading
            currentUser = null

            val result = repository.register(firebaseIdToken, name, email)

            result.onSuccess { authResponse ->
                sessionManager.saveSession(
                    token = authResponse.token,
                    userId = authResponse.user.id,
                    role = authResponse.user.role
                )

                FirebaseMessaging.getInstance().token
                    .addOnSuccessListener { fcmToken ->
                        viewModelScope.launch {
                            notificationRepository.registerDeviceToken(fcmToken)
                        }
                    }

                val currentUserResult = repository.getCurrentUser()

                currentUserResult.onSuccess { freshUser ->
                    currentUser = freshUser
                    uiState = AuthUiState.Success
                    onSuccess?.invoke()
                }.onFailure {
                    currentUser = authResponse.user
                    uiState = AuthUiState.Success
                    onSuccess?.invoke()
                }
            }.onFailure {
                currentUser = null
                uiState = AuthUiState.Error(it.message ?: "Registration failed.")
            }
        }
    }

    fun login(firebaseIdToken: String, onSuccess: (() -> Unit)? = null) {
        viewModelScope.launch {
            uiState = AuthUiState.Loading
            currentUser = null

            val result = repository.login(firebaseIdToken)

            result.onSuccess { authResponse ->
                sessionManager.saveSession(
                    token = authResponse.token,
                    userId = authResponse.user.id,
                    role = authResponse.user.role
                )

                FirebaseMessaging.getInstance().token
                    .addOnSuccessListener { fcmToken ->
                        viewModelScope.launch {
                            notificationRepository.registerDeviceToken(fcmToken)
                        }
                    }

                val currentUserResult = repository.getCurrentUser()

                currentUserResult.onSuccess { freshUser ->
                    currentUser = freshUser
                    uiState = AuthUiState.Success
                    onSuccess?.invoke()
                }.onFailure {
                    currentUser = authResponse.user
                    uiState = AuthUiState.Success
                    onSuccess?.invoke()
                }
            }.onFailure {
                currentUser = null
                uiState = AuthUiState.Error(it.message ?: "Login failed.")
            }
        }
    }

    fun validateSavedSession(
        onValid: () -> Unit,
        onInvalid: () -> Unit
    ) {
        val token = sessionManager.getToken()

        if (token.isNullOrBlank()) {
            onInvalid()
            return
        }

        viewModelScope.launch {
            splashUiState = SplashUiState.Loading

            val result = repository.getCurrentUser()

            result.onSuccess { user ->
                currentUser = user

                sessionManager.saveSession(
                    token = token,
                    userId = user.id,
                    role = user.role
                )

                FirebaseMessaging.getInstance().token
                    .addOnSuccessListener { fcmToken ->
                        viewModelScope.launch {
                            notificationRepository.registerDeviceToken(fcmToken)
                        }
                    }

                splashUiState = SplashUiState.Idle
                onValid()
            }.onFailure { error ->
                when (error) {
                    is StartupAuthException.Unauthorized -> {
                        sessionManager.clearSession()
                        currentUser = null
                        splashUiState = SplashUiState.Idle
                        onInvalid()
                    }

                    is StartupAuthException.Connection -> {
                        splashUiState = SplashUiState.Error(
                            "Can't connect. Please check your internet and try again."
                        )
                    }

                    else -> {
                        splashUiState = SplashUiState.Error(
                            error.message ?: "Something went wrong."
                        )
                    }
                }
            }
        }
    }

    fun loadCurrentUser(
        onSuccess: (() -> Unit)? = null,
        onFailure: (() -> Unit)? = null
    ) {
        val token = sessionManager.getToken()

        if (token.isNullOrBlank()) {
            currentUser = null
            onFailure?.invoke()
            return
        }

        viewModelScope.launch {
            val result = repository.getCurrentUser()

            result.onSuccess { user ->
                currentUser = user

                sessionManager.saveSession(
                    token = token,
                    userId = user.id,
                    role = user.role
                )

                onSuccess?.invoke()
            }.onFailure {
                currentUser = null
                sessionManager.clearSession()
                onFailure?.invoke()
            }
        }

    }

    fun logout() {
        sessionManager.clearSession()
        currentUser = null
        uiState = AuthUiState.Idle
        splashUiState = SplashUiState.Idle
    }
}