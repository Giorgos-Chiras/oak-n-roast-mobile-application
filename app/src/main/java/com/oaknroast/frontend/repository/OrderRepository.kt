package com.oaknroast.frontend.repository

import OrderDTO
import com.google.gson.Gson
import com.oaknroast.frontend.model.ApiError
import com.oaknroast.frontend.model.OrderDTOs.OrderCreateDTO
import com.oaknroast.frontend.model.OrderDTOs.OrderItemDTO
import com.oaknroast.frontend.remote.OrderApiService
import com.oaknroast.frontend.remote.RetrofitClient
import com.oaknroast.frontend.remote.safeApiCall

class OrderRepository(
    private val api: OrderApiService = RetrofitClient.orderApi
) {

    suspend fun getOrderById(id: Long): Result<OrderDTO> =
        safeApiCall { api.getOrderById(id) }

    suspend fun getAllOrders(): Result<List<OrderDTO>> =
        safeApiCall { api.getOrders() }

    suspend fun getOrdersByUserId(userId: Long): Result<List<OrderDTO>> =
        safeApiCall { api.getOrders(userId) }

    suspend fun createOrder(order: OrderCreateDTO): Result<OrderDTO> =
        safeApiCall { api.createOrder(order) }

    suspend fun updateOrderStatus(id: Long, status: String): Result<OrderDTO> =
        safeApiCall { api.updateOrderStatus(id, status) }

    suspend fun getOrderItemById(id: Long): Result<OrderItemDTO> =
        safeApiCall { api.getOrderItemById(id) }

    suspend fun getAllOrderItems(): Result<List<OrderItemDTO>> =
        safeApiCall { api.getOrderItems() }

    suspend fun getOrderItemsByOrderId(orderId: Long): Result<List<OrderItemDTO>> =
        safeApiCall { api.getOrderItems(orderId) }
}