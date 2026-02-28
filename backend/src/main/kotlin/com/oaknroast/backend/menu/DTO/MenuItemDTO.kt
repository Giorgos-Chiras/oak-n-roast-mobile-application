package com.oaknroast.backend.menu.DTO

import com.oaknroast.backend.customization.model.CustomizationOption
import com.oaknroast.backend.menu.enums.MenuItemCategory
import java.math.BigDecimal

data class MenuItemDTO(
    var id: Long? = null,
    var name: String?,
    var description: String?,
    var basePrice: BigDecimal,
    var category: String,
    var type: String,
    var customization: List<String>

)