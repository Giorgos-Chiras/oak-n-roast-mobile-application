package com.oaknroast.backend.order.DTO

import com.fasterxml.jackson.annotation.JsonProperty


class OrderItemCreateDTO (
    @JsonProperty("menu_item_id")
    val menuItemId: Long?,
    val quantity: Int,
    val customizations: List<Long> = emptyList(),
    val note: String? = null
)
