package com.oaknroast.frontend.repository

import com.oaknroast.frontend.model.UserDTOs.UpdateCurrentUserRequest
import com.oaknroast.frontend.model.UserDTOs.UpdateUserRequest
import com.oaknroast.frontend.model.UserDTOs.UserExistsResponse
import com.oaknroast.frontend.model.UserDTOs.UserResponse
import com.oaknroast.frontend.remote.apiservices.UserApiService
import com.oaknroast.frontend.remote.safeApiCall


class UserRepository(
    private val api: UserApiService
) {


    suspend fun getUserById(userId: Long): Result<UserResponse> =
        safeApiCall { api.getUserById(userId) }

    suspend fun getAllUsers(): Result<List<UserResponse>> =
        safeApiCall { api.getAllUsers() }

    suspend fun updateUser(
        userId: Long,
        request: UpdateUserRequest
    ): Result<UserResponse> =
        safeApiCall { api.updateUser(userId, request) }

    suspend fun disableUser(userId: Long): Result<UserResponse> =
        safeApiCall { api.disableUser(userId) }

    suspend fun getUserByPhoneNumber(phoneNumber: String): Result<UserResponse> =
        safeApiCall { api.getUserByPhoneNumber(phoneNumber) }

    suspend fun existsByPhoneNumber(phoneNumber: String): Result<UserExistsResponse> =
        safeApiCall { api.existsByPhoneNumber(phoneNumber) }

    suspend fun existsByEmail(email: String): Result<UserExistsResponse> =
        safeApiCall { api.existsByEmail(email) }

    suspend fun getMe(): Result<UserResponse> =
        safeApiCall { api.getMe() }

    suspend fun updateMe(request: UpdateCurrentUserRequest): Result<UserResponse> =
        safeApiCall { api.updateMe(request) }
}