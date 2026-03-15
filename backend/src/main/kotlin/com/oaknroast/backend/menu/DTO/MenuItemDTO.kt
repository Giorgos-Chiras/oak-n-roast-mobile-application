package com.oaknroast.backend.menu.DTO

import java.math.BigDecimal

data class MenuItemDTO(
    var id: Long? = null,
    var name: String?,
    var description: String?,
    var basePrice: BigDecimal,
    var category: String,
    var type: String,
    var customization: List<String>,
    var activeStatus: Boolean,
    var imagePath: String? = null

)