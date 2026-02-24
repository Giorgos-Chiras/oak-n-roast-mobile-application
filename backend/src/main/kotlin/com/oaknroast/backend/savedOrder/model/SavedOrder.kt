package com.oaknroast.backend.savedOrder.model
import com.oaknroast.backend.order.model.OrderItem

data class SavedOrder(
    val id: Long,
    val userId: Long,
    val name: String,
    val items: List<OrderItem>,
)
