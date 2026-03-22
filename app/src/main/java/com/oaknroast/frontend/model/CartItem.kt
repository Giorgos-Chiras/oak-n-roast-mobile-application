package com.oaknroast.frontend.model

import com.oaknroast.frontend.model.CustomizationDTOs.CustomizationDTO
import com.oaknroast.frontend.model.OrderDTOs.OrderItemCreateDTO

data class CartItem(
    val menuItemId: Long,
    val name: String,
    val imagePath: String?,
    val basePrice: Double,
    val selectedCustomizations: List<CustomizationDTO>,
    val quantity: Int,
    val note: String
)

fun CartItem.toOrderItemCreateDTO(): OrderItemCreateDTO {
    return OrderItemCreateDTO(
        menuItemId = menuItemId,
        quantity = quantity,
        customizations = selectedCustomizations.mapNotNull { it.id },
        note = note
    )
}