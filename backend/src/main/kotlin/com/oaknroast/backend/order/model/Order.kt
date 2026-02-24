package com.oaknroast.backend.order.model

import java.math.BigDecimal
import java.time.LocalDateTime

data class Order(
    val id: Long,
    //TODO: Change String to Object
    val items: List<String>,
    val totalAmount: BigDecimal,
    val finalAmount: BigDecimal,
    //TODO: Change to enum
    val status: String,
    val pickupTime: LocalDateTime,
    val createdAt: LocalDateTime,
)
