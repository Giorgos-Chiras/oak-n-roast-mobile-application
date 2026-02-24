package com.oaknroast.backend.order.model

import com.oaknroast.backend.orderItem.model.OrderItem
import java.time.LocalDateTime

data class Order(
    val id: Long,
    val items: List<OrderItem>,
    val totalAmount: Double,
    val finalAmount: Double,
    //TODO: Change to OrderStatus enum
    val status: String,
    val pickupTime: LocalDateTime,
    val createdAt: LocalDateTime
)
