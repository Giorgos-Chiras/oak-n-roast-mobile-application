package com.oaknroast.backend.order.DTO

import com.oaknroast.backend.customization.model.CustomizationOption
import com.oaknroast.backend.menu.model.MenuItem

 class OrderItemDTO(
    val id: Long? = null,
    val menuItemId: Long?,
    val quantity: Int,
    val customizations: List<CustomizationOption> = emptyList(),
    val note: String? = null
)
