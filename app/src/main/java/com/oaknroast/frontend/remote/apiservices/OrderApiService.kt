package com.oaknroast.frontend.remote.apiservices

import OrderDTO
import com.oaknroast.frontend.model.OrderDTOs.OrderCreateDTO
import com.oaknroast.frontend.model.OrderDTOs.OrderItemDTO
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface OrderApiService {

    @GET("orders/{id}")
    suspend fun getOrderById(
        @Path("id") id: Long
    ): Response<OrderDTO>

    @GET("orders")
    suspend fun getOrders(
        @Query("userId") userId: Long? = null
    ): Response<List<OrderDTO>>

    @POST("orders")
    suspend fun createOrder(
        @Body order: OrderCreateDTO
    ): Response<OrderDTO>

    @PUT("orders/{id}/{orderStatus}")
    suspend fun updateOrderStatus(
        @Path("id") id: Long,
        @Path("orderStatus") orderStatus: String
    ): Response<OrderDTO>

    @GET("orders/items/{id}")
    suspend fun getOrderItemById(
        @Path("id") id: Long
    ): Response<OrderItemDTO>

    @GET("orders/items")
    suspend fun getOrderItems(
        @Query("orderID") orderId: Long? = null
    ): Response<List<OrderItemDTO>>
}