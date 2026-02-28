package com.oaknroast.backend.menu.validator

import com.oaknroast.backend.customization.enums.CustomizationType
import com.oaknroast.backend.menu.DTO.MenuItemCreateDTO
import com.oaknroast.backend.menu.enums.MenuItemCategory
import com.oaknroast.backend.menu.exception.InvalidMenuItemException
import org.springframework.stereotype.Service
import java.math.BigDecimal

@Service
class MenuItemValidator {

    fun validateCreateMenuItem(item: MenuItemCreateDTO) {

        //Check empty fields
        if(item.name.isEmpty()) throw InvalidMenuItemException("Name is empty")
        if(item.basePrice == null) throw InvalidMenuItemException("Price is null")
        if(item.category.isEmpty()) throw InvalidMenuItemException("Category is null")
        if(item.type.isEmpty()) throw InvalidMenuItemException("Type is null")

        if(item.basePrice < BigDecimal.ZERO) {
            throw InvalidMenuItemException("Base price must be positive")
        }


        //Check category
        try {
            MenuItemCategory.valueOf(item.category)

        } catch (ex: IllegalArgumentException) {
            throw InvalidMenuItemException("Invalid category name ${item.category}")
        }

        // Check Type
        if(item.type!= "DRINK_ITEM" && item.type != "MENU_ITEM"){
            throw InvalidMenuItemException("Type ${item.type} not supported")
        }

        //Check customizations on menu item
        if(item.type != "DRINK_ITEM" && item.customization.isNotEmpty()){
            throw InvalidMenuItemException("Type ${item.type} does not support customization")
        }

        //Validate customizations
        for(item in item.customization){
            try {
                CustomizationType.valueOf(item)

            } catch (ex: IllegalArgumentException) {
                throw InvalidMenuItemException("Invalid customization type $item")
            }
        }
    }
}