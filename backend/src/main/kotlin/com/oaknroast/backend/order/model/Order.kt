package com.oaknroast.backend.order.model

import com.oaknroast.backend.order.enums.OrderStatus
import java.math.BigDecimal
import java.time.LocalDateTime

data class Order(
    val id: Long,
    val items: List<OrderItem>,
    val totalAmount: BigDecimal,
    val finalAmount: BigDecimal,
    val status: OrderStatus,
    val pickupTime: LocalDateTime,
    val createdAt: LocalDateTime,
)
