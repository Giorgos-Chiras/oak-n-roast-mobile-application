package com.oaknroast.backend.newsFeed.validator

import com.oaknroast.backend.customization.enums.CustomizationType
import com.oaknroast.backend.menu.DTO.MenuItemCreateDTO
import com.oaknroast.backend.menu.DTO.MenuItemUpdateDTO
import com.oaknroast.backend.menu.enums.MenuItemCategory
import com.oaknroast.backend.menu.exception.InvalidMenuItemException
import com.oaknroast.backend.menu.model.MenuItem
import org.springframework.stereotype.Service
import java.math.BigDecimal


/* TODO: Might not be needed */
@Service
class NewsPostValidator {

    fun validateCreateMenuItem(item: MenuItemCreateDTO) {
        validateEmptyFields(item)
        validateBasePrice(item.basePrice)
        validateCategory(item.category)
        validateType(item.type)
        validateCustomizations(item.type, item.customization)
    }

    fun validateMenuUpdateItem(item: MenuItemUpdateDTO) {
        if (item.name != null)
            if (item.name!!.isEmpty())
                throw InvalidMenuItemException("Name cannot be empty")


        validateBasePrice(item.basePrice)
        if (item.category != null) {
            validateCategory(item.category!!)
        }
    }

    fun validateAddCustomization(currentCustomization: List<CustomizationType>, customization: String) {

        //Chekc if customization is valid
        try {
            CustomizationType.valueOf(customization)
        } catch (ex: Exception) {
            throw InvalidMenuItemException("Invalid Customziation")
        }

        for (item in currentCustomization) {
            if (customization == item.toString())
                throw InvalidMenuItemException("Customization already exists")
        }
    }

    fun validateRemoveCustomization(currentCustomization: List<CustomizationType>, customization: String) {

        //Chekc if customization is valid
        try {
            CustomizationType.valueOf(customization)
        } catch (ex: Exception) {
            throw InvalidMenuItemException("Invalid Customization")
        }

        for (item in currentCustomization) {
            if (customization == item.toString())
                return
        }
        throw InvalidMenuItemException("Customization already exists")


    }

    private fun validateEmptyFields(item: MenuItemCreateDTO) {
        if (item.name.isBlank()) throw InvalidMenuItemException("Name is empty")
        if (item.basePrice == null) throw InvalidMenuItemException("Price is null")
        if (item.category.isEmpty()) throw InvalidMenuItemException("Category is null")
        if (item.type.isEmpty()) throw InvalidMenuItemException("Type is null")
    }

    private fun validateEmptyFields(item: MenuItem) {
        if (item.name.isBlank()) throw InvalidMenuItemException("Name is empty")
        if (item.basePrice == null) throw InvalidMenuItemException("Price is null")
    }

    private fun validateBasePrice(price: BigDecimal?) {
        if (price != null && price < BigDecimal.ZERO) {
            throw InvalidMenuItemException("Base price must be positive")
        }
    }

    private fun validateCategory(category: String) {
        println("Validating category $category")
        try {
            MenuItemCategory.valueOf(category)
        } catch (ex: IllegalArgumentException) {
            throw InvalidMenuItemException("Invalid category name $category")
        }
    }

    private fun validateType(type: String) {
        if (type != "DRINK_ITEM" && type != "MENU_ITEM") {
            throw InvalidMenuItemException("Type $type not supported")
        }
    }

    private fun validateCustomizations(type: String, customizations: List<String>) {
        if (type != "DRINK_ITEM" && customizations.isNotEmpty()) {
            throw InvalidMenuItemException("Type $type does not support customization")
        }

        val hasDuplicate =  customizations.size != customizations.toSet().size
        if(hasDuplicate)
            throw InvalidMenuItemException("Duplicate customizations")

        for (customization in customizations) {
            try {
                CustomizationType.valueOf(customization)
            } catch (ex: IllegalArgumentException) {
                throw InvalidMenuItemException("Invalid customization type $customization")
            }
        }
    }


}