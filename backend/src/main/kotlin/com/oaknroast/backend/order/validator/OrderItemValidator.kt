package com.oaknroast.backend.order.validator

import com.oaknroast.backend.customization.exception.InactiveCustomizationException
import com.oaknroast.backend.customization.service.CustomizationService
import com.oaknroast.backend.menu.exception.InactiveMenuItemException
import com.oaknroast.backend.menu.service.MenuItemService
import com.oaknroast.backend.order.DTO.OrderItemCreateDTO
import com.oaknroast.backend.order.exception.InvalidOrderItemDataException

import org.springframework.stereotype.Service

@Service
class OrderItemValidator(
    private val menuItemService: MenuItemService,
    private val customizationService: CustomizationService
) {

    fun validateOrderItem(dto: OrderItemCreateDTO) {
        validateMenuItemCustomisations(dto.menuItemId, dto.customizations)
        validateQuantity(dto.quantity)
        validateNote(dto.note)

    }

    private fun validateMenuItemCustomisations(menuItemId: Long?, customisationIDs: List<Long>) {
        val menuItem = menuItemService.getMenuItemById(menuItemId)
        println("DEBUG menuItemId=$menuItemId, name=${menuItem.name}, type=${menuItem.type}, customisations=$customisationIDs")


        if (menuItem.activeStatus == false)
            throw InactiveMenuItemException(menuItemId)


        if (customisationIDs.isNotEmpty() && menuItem.type == "MENU_ITEM")
            throw InvalidOrderItemDataException("Menu Item can't have customizations")

        //No customizations for menu items can stop now
        if (menuItem.type == "MENU_ITEM")
            return

        var allowedCustomisations = menuItem.customization

        for (id in customisationIDs) {
            var dto = customizationService.getCustomizationById(id)

            if (dto.activeStatus == false)
                throw InactiveCustomizationException(id)

            if (!allowedCustomisations.contains(dto.type))
                throw InvalidOrderItemDataException(
                    "Item has customization of type " +
                            "which isn't allowed"
                )
        }
    }


    private fun validateQuantity(quantity: Int) {
        if (quantity !in 1..99) {
            throw InvalidOrderItemDataException("Quantity must be between 1 and 99")
        }
    }

    private fun validateNote(note: String?) {
        note?.let {
            if (it.length > 100) throw InvalidOrderItemDataException("Note length must be at most 100 characters")
        }
    }
}


