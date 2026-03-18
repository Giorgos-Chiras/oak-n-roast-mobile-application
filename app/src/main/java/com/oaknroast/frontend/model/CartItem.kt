package com.oaknroast.frontend.model

data class CartItem(
    val menuItemId: Long,
    val name: String,
    val imagePath: String?,
    val basePrice: Double,
    val selectedCustomizations: List<String>,
    val quantity: Int
)