package com.oaknroast.backend.order.DTO

import com.oaknroast.backend.customization.model.CustomizationOption

class OrderItemCreateDTO (
    val menuItemId: Long?,
    val quantity: Int,
    val customizations: List<CustomizationOption> = emptyList(),
    val note: String? = null
)
