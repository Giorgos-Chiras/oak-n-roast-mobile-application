package com.oaknroast.backend.menu.model
import jakarta.persistence.*

import com.oaknroast.backend.customization.enums.CustomizationType
import com.oaknroast.backend.menu.enums.MenuItemCategory
import java.math.BigDecimal

@Entity
@DiscriminatorValue("DRINK_ITEM")

 open class DrinkItem(
      name: String,
      description: String?,
      basePrice: BigDecimal,
      category: MenuItemCategory,
      activeStatus: Boolean,
      imagePath: String?,

    @ElementCollection
    @Enumerated(EnumType.STRING)
    var availableCustomizations: MutableList<CustomizationType> = mutableListOf(),
) : MenuItem(name = name, description = description, basePrice = basePrice,
    category =  category,activeStatus = activeStatus,imagePath = imagePath)
