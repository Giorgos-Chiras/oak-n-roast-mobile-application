package com.oaknroast.frontend.repository

import android.util.Log
import com.google.gson.Gson
import com.oaknroast.frontend.model.AuthDTOs.*
import com.oaknroast.frontend.remote.apiservices.AuthApiService


data class ErrorResponseDto(
    val message: String? = null
)

class AuthRepository(
    private val api: AuthApiService
) {

    private fun mapAuthError(raw: String?): String {
        if (raw.isNullOrBlank()) {
            return "Something went wrong. Please try again."
        }

        val message = try {
            Gson().fromJson(raw, ErrorResponseDto::class.java)?.message.orEmpty()
        } catch (e: Exception) {
            raw
        }

        Log.d("mapAuthError", message)

        return when {
            message.contains("phone number already", ignoreCase = true) ->
                "This phone number is already registered."

            message.contains("email already", ignoreCase = true) ->
                "This email is already registered."

            message.contains("does not exist", ignoreCase = true) ->
                "No account exists for this phone number."

            message.contains("user not found", ignoreCase = true) ->
                "No account exists for this phone number."

            message.contains("disabled", ignoreCase = true) ->
                "This account is disabled."

            else ->
                if (message.isNotBlank()) message else "Something went wrong. Please try again."
        }
    }

    suspend fun checkLogin(phoneNumber: String): Result<Unit> {
        return try {
            val response = api.checkLogin(CheckLoginRequestDto(phoneNumber))
            val errorText = response.errorBody()?.string()

            Log.d("AUTH_CHECK_LOGIN", "code=${response.code()} error=$errorText")

            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(mapAuthError(errorText)))
            }
        } catch (e: Exception) {
            Log.e("AUTH_CHECK_LOGIN", "exception=${e.message}", e)
            Result.failure(Exception("Could not connect. Please try again."))
        }
    }


    suspend fun checkRegister(
        email: String,
        phoneNumber: String
    ): Result<Unit> {
        return try {
            val response = api.checkRegister(
                CheckRegisterRequestDto(
                    email = email,
                    phoneNumber = phoneNumber
                )
            )
            val errorText = response.errorBody()?.string()

            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(mapAuthError(errorText)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Could not connect. Please try again."))
        }
    }

    suspend fun login(firebaseIdToken: String): Result<AuthResponseDto> {
        return try {
            val response = api.login(LoginRequestDto(firebaseIdToken))
            val errorText = response.errorBody()?.string()

            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception(mapAuthError(errorText)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Could not connect. Please try again."))
        }
    }

    suspend fun register(
        firebaseIdToken: String,
        fullName: String,
        email: String
    ): Result<AuthResponseDto> {
        return try {
            val response = api.register(
                RegisterRequestDto(
                    firebaseIdToken = firebaseIdToken,
                    fullName = fullName,
                    email = email
                )
            )
            val errorText = response.errorBody()?.string()

            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception(mapAuthError(errorText)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Could not connect. Please try again."))
        }
    }

    suspend fun getCurrentUser(): Result<UserDto> {
        return try {
            val response = api.getMe()
            val errorText = response.errorBody()?.string()

            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception(mapAuthError(errorText)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Could not connect. Please try again."))
        }
    }
}