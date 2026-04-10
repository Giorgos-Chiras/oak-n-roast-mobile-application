package com.oaknroast.backend.savedOrder.service


import OrderDTO
import com.oaknroast.backend.savedOrder.DTO.CreateSavedOrderRequest
import com.oaknroast.backend.savedOrder.DTO.SavedOrderDto
import java.time.LocalDateTime

interface SavedOrderService {
    fun getSavedOrderById(id: Long): SavedOrderDto
    fun getSavedOrdersByUserId(userId: Long?): List<SavedOrderDto>
    fun reorderFromSaved(savedOrderId: Long, pickupTime: LocalDateTime?): OrderDTO
    fun createSavedOrder(request: CreateSavedOrderRequest): SavedOrderDto
    fun deleteSavedOrder(id: Long)
    fun isOrderSaved(orderId: Long): Boolean;
}