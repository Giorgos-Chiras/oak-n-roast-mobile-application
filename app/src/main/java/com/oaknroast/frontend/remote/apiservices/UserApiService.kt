package com.oaknroast.frontend.remote.apiservices

import com.oaknroast.frontend.model.UserDTOs.UpdateCurrentUserRequest
import com.oaknroast.frontend.model.UserDTOs.UpdateUserRequest
import com.oaknroast.frontend.model.UserDTOs.UserExistsResponse
import com.oaknroast.frontend.model.UserDTOs.UserResponse
import retrofit2.Response
import retrofit2.http.*

interface UserApiService {


    @GET("users/{userId}")
    suspend fun getUserById(
        @Path("userId") userId: Long
    ): Response<UserResponse>

    @GET("users")
    suspend fun getAllUsers(): Response<List<UserResponse>>

    @PUT("users/{userId}")
    suspend fun updateUser(
        @Path("userId") userId: Long,
        @Body request: UpdateUserRequest
    ): Response<UserResponse>

    @PATCH("users/{userId}/disable")
    suspend fun disableUser(
        @Path("userId") userId: Long
    ): Response<UserResponse>

    @GET("users/by-phone")
    suspend fun getUserByPhoneNumber(
        @Query(value = "phoneNumber", encoded = true) phoneNumber: String
    ): Response<UserResponse>

    @GET("users/exists/phone")
    suspend fun existsByPhoneNumber(
        @Query("phoneNumber") phoneNumber: String
    ): Response<UserExistsResponse>

    @GET("users/exists/email")
    suspend fun existsByEmail(
        @Query("email") email: String
    ): Response<UserExistsResponse>

    @GET("users/me")
    suspend fun getMe(): Response<UserResponse>

    @PATCH("users")
    suspend fun updateMe(
        @Body request: UpdateCurrentUserRequest
    ): Response<UserResponse>

    @PUT("users/{userId}/change-role/{role}")
    suspend fun updateRole(
        @Path("userId") userId: Long,
        @Path("role") role: String
    ): Response<UserResponse>
}