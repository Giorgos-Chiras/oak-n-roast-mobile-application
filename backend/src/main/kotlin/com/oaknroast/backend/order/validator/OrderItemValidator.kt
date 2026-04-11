package com.oaknroast.backend.order.validator

import com.oaknroast.backend.customization.exception.InactiveCustomizationException
import com.oaknroast.backend.customization.service.CustomizationService
import com.oaknroast.backend.menu.exception.InactiveMenuItemException
import com.oaknroast.backend.menu.model.DrinkItem
import com.oaknroast.backend.menu.service.MenuItemService
import com.oaknroast.backend.order.DTO.OrderItemCreateDTO
import com.oaknroast.backend.order.exception.InvalidOrderItemDataException
import org.hibernate.Hibernate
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
        val menuItem = menuItemService.getEntityById(menuItemId)

            println(
                "MenuItem Debug -> " +
                        "id=${menuItem.id}, " +
                        "name='${menuItem.name}', " +
                        "proxyType=${menuItem::class.simpleName}, " +
                        "realType=${Hibernate.getClass(menuItem).simpleName}, " +
                        "category=${menuItem.category}, " +
                        "price=${menuItem.basePrice}, " +
                        "active=${menuItem.activeStatus}"
            )

        if (menuItem.activeStatus == false) {
            throw InactiveMenuItemException(menuItemId)
        }


        if (menuItem !is DrinkItem) {
            return
        }

        val allowedCustomisations = menuItem.availableCustomizations

        for (id in customisationIDs) {
            val customization = customizationService.getEntityById(id)

            if (customization.activeStatus == false) {
                throw InactiveCustomizationException(id)
            }

            if (!allowedCustomisations.contains(customization.type)) {
                throw InvalidOrderItemDataException(
                    "Item has customization of type which isn't allowed"
                )
            }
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


