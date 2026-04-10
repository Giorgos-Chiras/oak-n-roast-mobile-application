package com.oaknroast.frontend.repository

import OrderDTO
import com.oaknroast.frontend.model.SavedOrderDTOs.CreateSavedOrderRequest
import com.oaknroast.frontend.model.SavedOrderDTOs.SavedOrderDto
import com.oaknroast.frontend.remote.apiservices.SavedOrderApiService
import com.oaknroast.frontend.remote.safeApiCall
import com.oaknroast.frontend.remote.safeApiCallUnit

import java.time.LocalDateTime

class SavedOrderRepository(
    private val api: SavedOrderApiService
) {

    suspend fun getSavedOrder(id: Long): Result<SavedOrderDto> =
        safeApiCall { api.getSavedOrder(id) }

    suspend fun getSavedOrders(userId: Long? = null): Result<List<SavedOrderDto>> =
        safeApiCall { api.getSavedOrders(userId) }

    suspend fun createSavedOrder(
        request: CreateSavedOrderRequest
    ): Result<SavedOrderDto> =
        safeApiCall { api.createSavedOrder(request) }

    suspend fun reorderSavedOrder(
        id: Long,
        pickupTime: LocalDateTime? = null
    ): Result<OrderDTO> =
        safeApiCall { api.reorderSavedOrder(id, pickupTime?.toString()) }

    suspend fun deleteSavedOrder(id: Long): Result<Unit> =
        safeApiCallUnit { api.deleteSavedOrder(id) }
}