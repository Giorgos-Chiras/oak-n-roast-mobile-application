package com.oaknroast.frontend.remote.apiservices

import com.oaknroast.frontend.model.AuthDTOs.RegisterDeviceTokenRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface NotificationApiService {

    @POST("/notifications/tokens")
    suspend fun registerDeviceToken(
        @Body request: RegisterDeviceTokenRequest
    ): Response<Unit>
}