package com.oaknroast.backend.menu.mapper

import com.oaknroast.backend.menu.DTO.MenuItemDTO
import com.oaknroast.backend.menu.model.DrinkItem
import com.oaknroast.backend.menu.model.MenuItem
import org.springframework.stereotype.Service
import java.math.BigDecimal

@Service
class MenuItemMapper {

    fun toDTO(menuItem: MenuItem): MenuItemDTO {
        val id: Long? = menuItem.id
        val name: String = menuItem.name
        val description: String = menuItem.description
        val basePrice: BigDecimal = menuItem.basePrice
        val category: String = menuItem.category?.name ?: "OTHER"
        val type: String
        val customizations: MutableList<String> = mutableListOf()


        if (menuItem is DrinkItem) {
            type = "DRINK_ITEM"

            for (item in menuItem.availableCustomizations) {
                customizations.add(item.toString())
            }

        } else {
            type = "MENU_ITEM"
            customizations.add("None")
        }
        return MenuItemDTO(id, name, description, basePrice, category, type, customizations)
    }


}
