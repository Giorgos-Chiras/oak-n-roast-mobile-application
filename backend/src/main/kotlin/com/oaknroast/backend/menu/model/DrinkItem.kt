package com.oaknroast.backend.menu.model
import jakarta.persistence.*

import com.oaknroast.backend.customization.enums.CustomizationType
import com.oaknroast.backend.menu.enums.MenuItemCategory
import java.math.BigDecimal

@Entity
@DiscriminatorValue("DRINK_ITEM")
class DrinkItem(
    override var id: Long? = null,
    override var name: String,
    override var description: String,
    override var basePrice: BigDecimal,
    override var category: MenuItemCategory,

    @ElementCollection
    @Enumerated(EnumType.STRING)
    var availableCustomizations: MutableSet<CustomizationType> = mutableSetOf()
) : MenuItem(id, name, description, basePrice, category)
