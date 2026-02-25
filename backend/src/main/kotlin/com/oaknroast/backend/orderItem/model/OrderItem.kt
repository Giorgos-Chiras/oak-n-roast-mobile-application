package com.oaknroast.backend.orderItem.model

data class OrderItem(
    val id: Long,
    val menuItemId: Long,
    val quantity: Int,
    //TODO: Change to object instead of string
    val customizations: List<String>,
    val note: String
)
