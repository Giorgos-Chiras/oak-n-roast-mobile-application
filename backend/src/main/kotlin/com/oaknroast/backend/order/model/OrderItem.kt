package com.oaknroast.backend.order.model

data class OrderItem(
    val id: Long,
    val menuItemId: Long,
    val quantity: Int,
    //TODO: Chnage to enum
    val customizations: List<String>,
    val note: String
)
