package com.oaknroast.frontend.model.OrderDTOs

data class OrderItemDTO(
     val id: Long? = null,
     val menuItemName: String?,
     val orderID: Long?,
     val quantity: Int,
     val customizations: List<String> = emptyList(),
     val note: String? = null,
     val price: Double?,
     val imagePath: String? = null,
)
