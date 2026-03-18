package com.oaknroast.frontend.repository

import OrderDTO
import com.google.gson.Gson
import com.oaknroast.frontend.model.ApiError
import com.oaknroast.frontend.model.OrderDTOs.OrderCreateDTO
import com.oaknroast.frontend.model.OrderDTOs.OrderItemDTO
import com.oaknroast.frontend.remote.OrderApiService
import com.oaknroast.frontend.remote.RetrofitClient

class OrderRepository(
    private val api: OrderApiService = RetrofitClient.orderApi
) {

    private fun extractErrorMessage(responseCode: Int, errorBody: String?): String {
        return errorBody?.takeIf { it.isNotBlank() } ?: "Request failed: $responseCode"
    }

    suspend fun getOrderById(id: Long): Result<OrderDTO> {
        return try {
            val response = api.getOrderById(id)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val message = extractErrorMessage(
                    response.code(),
                    response.errorBody()?.string()
                )
                Result.failure(Exception(message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAllOrders(): Result<List<OrderDTO>> {
        return try {
            val response = api.getOrders()
            if (response.isSuccessful) {
                Result.success(response.body().orEmpty())
            } else {
                val message = extractErrorMessage(
                    response.code(),
                    response.errorBody()?.string()
                )
                Result.failure(Exception(message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getOrdersByUserId(userId: Long): Result<List<OrderDTO>> {
        return try {
            val response = api.getOrders(userId)
            if (response.isSuccessful) {
                Result.success(response.body().orEmpty())
            } else {
                val message = extractErrorMessage(
                    response.code(),
                    response.errorBody()?.string()
                )
                Result.failure(Exception(message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createOrder(order: OrderCreateDTO): Result<OrderDTO> {
        return try {
            val response = api.createOrder(order)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val message = extractErrorMessage(
                    response.code(),
                    response.errorBody()?.string()
                )
                Result.failure(Exception(message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateOrderStatus(id: Long, status: String): Result<OrderDTO> {
        return try {
            val response = api.updateOrderStatus(id, status)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val message = extractErrorMessage(
                    response.code(),
                    response.errorBody()?.string()
                )
                Result.failure(Exception(message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getOrderItemById(id: Long): Result<OrderItemDTO> {
        return try {
            val response = api.getOrderItemById(id)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val message = extractErrorMessage(
                    response.code(),
                    response.errorBody()?.string()
                )
                Result.failure(Exception(message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAllOrderItems(): Result<List<OrderItemDTO>> {
        return try {
            val response = api.getOrderItems()
            if (response.isSuccessful) {
                Result.success(response.body().orEmpty())
            } else {
                val message = extractErrorMessage(
                    response.code(),
                    response.errorBody()?.string()
                )
                Result.failure(Exception(message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getOrderItemsByOrderId(orderId: Long): Result<List<OrderItemDTO>> {
        return try {
            val response = api.getOrderItems(orderId)
            if (response.isSuccessful) {
                Result.success(response.body().orEmpty())
            } else {
                val message = extractErrorMessage(
                    response.code(),
                    response.errorBody()?.string()
                )
                Result.failure(Exception(message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}