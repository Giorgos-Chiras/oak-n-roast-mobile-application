package com.oaknroast.backend.menu.model

import com.oaknroast.backend.menu.enums.MenuItemCategory
import java.math.BigDecimal

//Open because DrinkItem inherits from it
open class MenuItem(
    open val id: Long,
    open val name: String,
    open val description: String,
    open val basePrice: BigDecimal,
    open val category: MenuItemCategory
)
