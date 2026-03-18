package com.oaknroast.frontend.model.OrderDTOs

data class OrderCreateDTO(
    val items: List<OrderItemCreateDTO> = emptyList(),
    val pickupTime: String?
)

