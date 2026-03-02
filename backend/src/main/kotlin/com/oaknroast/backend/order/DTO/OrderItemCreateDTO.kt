package com.oaknroast.backend.order.DTO

import com.oaknroast.backend.customization.model.Customization

class OrderItemCreateDTO (
    val menuItemId: Long?,
    val quantity: Int,
    val customizations: List<Customization> = emptyList(),
    val note: String? = null
)
