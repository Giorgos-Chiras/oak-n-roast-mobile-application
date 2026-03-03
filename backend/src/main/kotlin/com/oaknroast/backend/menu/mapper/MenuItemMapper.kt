package com.oaknroast.backend.menu.mapper

import com.oaknroast.backend.customization.enums.CustomizationType
import com.oaknroast.backend.menu.DTO.MenuItemCreateDTO
import com.oaknroast.backend.menu.DTO.MenuItemDTO
import com.oaknroast.backend.menu.enums.MenuItemCategory
import com.oaknroast.backend.menu.model.DrinkItem
import com.oaknroast.backend.menu.model.MenuItem
import org.springframework.stereotype.Service
import java.math.BigDecimal

@Service
class MenuItemMapper {

    fun toDTO(menuItem: MenuItem): MenuItemDTO {
        val id: Long? = menuItem.id
        val name: String = menuItem.name
        val description: String? = menuItem.description
        val basePrice: BigDecimal = menuItem.basePrice
        val category: String = menuItem.category.name
        val type: String
        val customizations: MutableList<String> = mutableListOf()
        var activeStatus: Boolean = menuItem.activeStatus


        if (menuItem is DrinkItem) {
            type = "DRINK_ITEM"

            for (item in menuItem.availableCustomizations) {
                customizations.add(item.toString())
            }

        } else {
            type = "MENU_ITEM"

        }

        return MenuItemDTO(id, name, description, basePrice, category, type, customizations,activeStatus)
    }

    fun toEntity(menuItem: MenuItemCreateDTO): MenuItem {
        var name: String = menuItem.name
        var description: String? = menuItem.description
        var basePrice: BigDecimal = menuItem.basePrice
        var category: MenuItemCategory = MenuItemCategory.OTHER
        var activeStatus: Boolean = true

        category = MenuItemCategory.valueOf(menuItem.category)


        var type: String = menuItem.type
        if (type == "DRINK_ITEM") {
            var customization: List<String> = menuItem.customization
            var availableCustomizations: MutableList<CustomizationType> = mutableListOf()

            for (item in customization) {
                availableCustomizations.add(CustomizationType.valueOf(item))
            }


            return DrinkItem(name, description, basePrice, category, activeStatus, availableCustomizations)
        } else {
            return MenuItem(
                name = name, description = description, basePrice = basePrice,
                category = category, activeStatus = activeStatus
            )
        }
    }


}
