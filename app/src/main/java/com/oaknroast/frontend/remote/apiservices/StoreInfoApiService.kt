package com.oaknroast.frontend.remote.apiservices

import com.oaknroast.frontend.model.StoreInfoDTOs.StoreInfoDTO
import com.oaknroast.frontend.model.StoreInfoDTOs.StoreInfoUpdateDTO
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface StoreInfoApiService {

    @GET("/store-info")
    suspend fun getStoreInfo(): Response<StoreInfoDTO>

    @GET("/store-info/{id}")
    suspend fun getStoreInfoById(
        @Path("id") id: Long
    ): Response<StoreInfoDTO>

    @GET("/store-info/opening-hours")
    suspend fun getOpeningHours(): Response<String>

    @GET("/store-info/cashback-rate")
    suspend fun getCashbackRate(): Response<Double>

    @POST("/store-info")
    suspend fun addStoreInfo(
        @Body dto: StoreInfoDTO
    ): Response<StoreInfoDTO>

    @PUT("/store-info/{id}")
    suspend fun updateStoreInfo(
        @Path("id") id: Long,
        @Body dto: StoreInfoUpdateDTO
    ): Response<StoreInfoDTO>

    @PUT("/store-info/{id}/toggle-closed")
    suspend fun toggleStoreClosed(
        @Path("id") id: Long
    ): Response<StoreInfoDTO>

    @DELETE("/store-info/{id}")
    suspend fun deleteStoreInfo(
        @Path("id") id: Long
    ): Response<Unit>
}