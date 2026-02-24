package com.oaknroast.backend.order.model

import com.oaknroast.backend.customization.model.CustomizationOption

data class OrderItem(
    val id: Long,
    val menuItemId: Long,
    val quantity: Int,
    val customizations: List<CustomizationOption>,
    val note: String
)
