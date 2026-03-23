package com.oaknroast.frontend.remote.apiservices

import com.oaknroast.frontend.model.AuthDTOs.AuthResponseDto
import com.oaknroast.frontend.model.AuthDTOs.CheckLoginRequestDto
import com.oaknroast.frontend.model.AuthDTOs.CheckRegisterRequestDto
import com.oaknroast.frontend.model.AuthDTOs.LoginRequestDto
import com.oaknroast.frontend.model.AuthDTOs.RegisterRequestDto
import com.oaknroast.frontend.model.AuthDTOs.UserDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApiService {

    @POST("auth/register")
    suspend fun register(
        @Body request: RegisterRequestDto
    ): Response<AuthResponseDto>

    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequestDto
    ): Response<AuthResponseDto>

    @GET("users/me")
    suspend fun getMe(): Response<UserDto>

    @POST("auth/check-login")
    suspend fun checkLogin(
        @Body request: CheckLoginRequestDto
    ): Response<Unit>

    @POST("auth/check-register")
    suspend fun checkRegister(
        @Body request:  CheckRegisterRequestDto
    ): Response<Unit>

}