package com.oaknroast.frontend.remote.apiservices

import OrderDTO
import com.oaknroast.frontend.model.SavedOrderDTOs.CreateSavedOrderRequest
import com.oaknroast.frontend.model.SavedOrderDTOs.SavedOrderDto
import retrofit2.Response
import retrofit2.http.*


interface SavedOrderApiService {

    @GET("saved-orders/{id}")
    suspend fun getSavedOrder(
        @Path("id") id: Long
    ): Response<SavedOrderDto>

    @GET("saved-orders")
    suspend fun getSavedOrders(
        @Query("userId") userId: Long? = null
    ): Response<List<SavedOrderDto>>

    @POST("saved-orders")
    suspend fun createSavedOrder(
        @Body request: CreateSavedOrderRequest
    ): Response<SavedOrderDto>

    @POST("saved-orders/{id}/reorder")
    suspend fun reorderSavedOrder(
        @Path("id") id: Long,
        @Query("pickupTime") pickupTime: String? = null
    ): Response<OrderDTO>

    @DELETE("saved-orders/{id}")
    suspend fun deleteSavedOrder(
        @Path("id") id: Long
    ): Response<Unit>
}