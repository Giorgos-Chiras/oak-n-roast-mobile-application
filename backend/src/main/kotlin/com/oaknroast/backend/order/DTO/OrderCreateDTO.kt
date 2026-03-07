package com.oaknroast.backend.order.DTO

import java.math.BigDecimal
import java.time.LocalDateTime

class OrderCreateDTO(
    val items: List<OrderItemCreateDTO> = emptyList(),
    val pickupTime: LocalDateTime?
)

