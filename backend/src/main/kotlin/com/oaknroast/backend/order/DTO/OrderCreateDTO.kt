package com.oaknroast.backend.order.DTO

import java.math.BigDecimal
import java.time.LocalDateTime

class OrderCreateDTO(
    val totalAmount: BigDecimal?,
    val finalAmount: BigDecimal?,
    val pickupTime: LocalDateTime?,
    val items: List<OrderItemDTO> = emptyList()
)

