package com.oaknroast.frontend.model.OrderDTOs

import com.google.gson.annotations.SerializedName

data class OrderItemCreateDTO (
    @SerializedName("menu_item_id")
    val menuItemId: Long,
    val quantity: Int,
    val customizations: List<Long> = emptyList(),
    val note: String? = null
)
