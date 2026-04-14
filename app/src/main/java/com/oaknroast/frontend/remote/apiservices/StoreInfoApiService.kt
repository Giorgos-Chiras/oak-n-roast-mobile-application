package com.oaknroast.frontend.remote.apiservices

import com.oaknroast.frontend.model.StoreInfoDTOs.StoreInfoDTO
import com.oaknroast.frontend.model.StoreInfoDTOs.StoreInfoUpdateDTO
import retrofit2.Response
import retrofit2.http.*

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

    @PUT("/store-info/{id}/force-open")
    suspend fun forceOpenStore(
        @Path("id") id: Long
    ): Response<StoreInfoDTO>

    @PUT("/store-info/{id}/force-close")
    suspend fun forceCloseStore(
        @Path("id") id: Long
    ): Response<StoreInfoDTO>

    @PUT("/store-info/{id}/clear-override")
    suspend fun clearStoreOverride(
        @Path("id") id: Long
    ): Response<StoreInfoDTO>

    @DELETE("/store-info/{id}")
    suspend fun deleteStoreInfo(
        @Path("id") id: Long
    ): Response<Unit>
}