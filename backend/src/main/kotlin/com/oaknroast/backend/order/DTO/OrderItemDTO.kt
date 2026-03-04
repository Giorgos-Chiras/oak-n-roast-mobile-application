package com.oaknroast.backend.order.DTO


class OrderItemDTO(
     val id: Long? = null,
     val menuItemName: String?,
     val orderID: Long?,
     val quantity: Int,
     val customizations: List<String> = emptyList(),
     val note: String? = null
)
