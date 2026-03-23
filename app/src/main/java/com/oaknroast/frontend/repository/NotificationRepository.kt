package com.oaknroast.frontend.repository

import com.oaknroast.frontend.model.AuthDTOs.RegisterDeviceTokenRequest
import com.oaknroast.frontend.remote.apiservices.NotificationApiService

class NotificationRepository(
    private val api: NotificationApiService
) {
    suspend fun registerDeviceToken(token: String): Result<Unit> {
        return try {
            val response = api.registerDeviceToken(
                RegisterDeviceTokenRequest(token)
            )

            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to register device token"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}