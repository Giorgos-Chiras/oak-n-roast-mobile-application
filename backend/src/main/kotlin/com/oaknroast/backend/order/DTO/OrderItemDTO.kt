package com.oaknroast.backend.order.DTO

import java.math.BigDecimal


class OrderItemDTO(
     val id: Long? = null,
     val menuItemName: String?,
     val orderID: Long?,
     val quantity: Int,
     val customizations: List<String> = emptyList(),
     val note: String? = null,
     val price: BigDecimal?,
     val imagePath: String? = null,
)
