package com.oaknroast.backend.menu.model

import com.oaknroast.backend.customization.enums.CustomizationType
import com.oaknroast.backend.menu.enums.MenuItemCategory
import java.math.BigDecimal

data class DrinkItem(
    override val id: Long,
    override val name: String,
    override val description: String,
    override val basePrice: BigDecimal,
    override val category: MenuItemCategory,
    val availableCustomizations: List<CustomizationType>
) : MenuItem(id, name, description, basePrice, category)
