package com.oaknroast.frontend.model

import com.oaknroast.frontend.model.CustomizationDTOs.CustomizationDTO

data class CartItem(
    val menuItemId: Long,
    val name: String,
    val imagePath: String?,
    val basePrice: Double,
    val selectedCustomizations: List<CustomizationDTO>,
    val quantity: Int,
    val note: String
)