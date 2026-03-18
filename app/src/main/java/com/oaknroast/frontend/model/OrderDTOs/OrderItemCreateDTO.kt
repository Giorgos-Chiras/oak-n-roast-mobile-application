package com.oaknroast.frontend.model.OrderDTOs

data class OrderItemCreateDTO (
    val menuItemId: Long?,
    val quantity: Int,
    val customizations: List<Long> = emptyList(),
    val note: String? = null
)
