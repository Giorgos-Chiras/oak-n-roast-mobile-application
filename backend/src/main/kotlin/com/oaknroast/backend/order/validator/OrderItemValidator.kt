package com.oaknroast.backend.order.validator

import com.oaknroast.backend.customization.enums.CustomizationType
import com.oaknroast.backend.customization.exception.InactiveCustomizationException
import com.oaknroast.backend.customization.model.Customization
import com.oaknroast.backend.customization.service.CustomizationService
import com.oaknroast.backend.menu.exception.InactiveMenuItemException
import com.oaknroast.backend.menu.service.MenuItemService
import com.oaknroast.backend.order.DTO.OrderItemCreateDTO
import com.oaknroast.backend.order.exception.InvalidOrderItemDataException
import com.oaknroast.backend.order.exception.OrderNotFoundException
import com.oaknroast.backend.order.repository.OrderRepository
import org.springframework.stereotype.Service

@Service
class OrderItemValidator(
    private val menuItemService: MenuItemService,
    private val orderRepository: OrderRepository,
    private val customizationService: CustomizationService
) {

    fun validateOrderItem(dto: OrderItemCreateDTO) {
        validateMenuItemCustomisations(dto.menuItemId,dto.customizations)
        validateOrder(dto.orderID)
        validateQuantity(dto.quantity)
        validateNote(dto.note)

    }

    private fun validateMenuItemCustomisations(menuItemId: Long, customisationIDs: List<Long>) {
        val menuItem = menuItemService.getMenuItemById(menuItemId)
        if (menuItem.activeStatus == false)
            throw InactiveMenuItemException(menuItemId)

        var allowedCustomisations = menuItem.customization

        if(customisationIDs.isNotEmpty() && menuItem.type == "MENU_ITEM")
            throw InvalidOrderItemDataException("Menu Item can't have customizations")

        for (id in customisationIDs) {
            var dto = customizationService.getCustomizationById(id)

            if (dto.activeStatus == false)
                throw InactiveCustomizationException(id)

            if(!allowedCustomisations.contains(dto.type))
                throw InvalidOrderItemDataException("Item has customization of type " +
                        "which isn't allowed")
        }
    }

    private fun validateMenuItem(id: Long) {
        val dto = menuItemService.getMenuItemById(id)
        if (dto.activeStatus == false)
            throw InactiveMenuItemException(id)

    }

    //TODO: Validate user id
    private fun validateOrder(id: Long?) {
        if (id == null) {
            throw InvalidOrderItemDataException("Invalid order id.")
        }
        orderRepository.findOrderById(id).orElseThrow { OrderNotFoundException(id) }

    }

    private fun validateCustomizations(ids: List<Long>) {
        for (id in ids) {
            var dto = customizationService.getCustomizationById(id)
            if (dto.activeStatus == false)
                throw InactiveCustomizationException(id)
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


