package com.oaknroast.frontend.repository

import com.oaknroast.frontend.model.UserDTOs.UpdateCurrentUserRequest
import com.oaknroast.frontend.model.UserDTOs.UpdateUserRequest
import com.oaknroast.frontend.model.UserDTOs.UserResponse
import com.oaknroast.frontend.remote.apiservices.UserApiService
import com.oaknroast.frontend.remote.safeApiCall


class UserRepository(
    private val api: UserApiService
) {


    suspend fun getAllUsers(): Result<List<UserResponse>> =
        safeApiCall { api.getAllUsers() }

    suspend fun updateUser(
        userId: Long,
        request: UpdateUserRequest
    ): Result<UserResponse> =
        safeApiCall { api.updateUser(userId, request) }

    suspend fun disableUser(userId: Long): Result<UserResponse> =
        safeApiCall { api.disableUser(userId) }

    suspend fun getUserByPhoneNumber(phoneNumber: String): Result<UserResponse> {
        val normalizedPhone = if (phoneNumber.trim().startsWith("+")) {
            phoneNumber.trim()
        } else {
            "+357${phoneNumber.trim()}"
        }

        val encodedPhone = java.net.URLEncoder.encode(normalizedPhone, "UTF-8")

        return safeApiCall { api.getUserByPhoneNumber(encodedPhone) }
    }


    suspend fun updateMe(request: UpdateCurrentUserRequest): Result<UserResponse> =
        safeApiCall { api.updateMe(request) }

}