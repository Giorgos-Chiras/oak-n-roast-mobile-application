package com.oaknroast.backend.order.mapper

import com.oaknroast.backend.customization.model.Customization
import com.oaknroast.backend.customization.service.CustomizationService
import com.oaknroast.backend.menu.model.MenuItem
import com.oaknroast.backend.menu.service.MenuItemService
import com.oaknroast.backend.order.DTO.OrderItemCreateDTO
import com.oaknroast.backend.order.DTO.OrderItemDTO
import com.oaknroast.backend.order.exception.OrderNotFoundException
import com.oaknroast.backend.order.model.Order
import com.oaknroast.backend.order.model.OrderItem
import com.oaknroast.backend.order.repository.OrderRepository
import org.springframework.stereotype.Service

@Service
class OrderItemMapper(
    private val menuItemService: MenuItemService,
    private val orderRepository: OrderRepository,
    private val customizationService: CustomizationService,
) {

    fun toDTO(item: OrderItem): OrderItemDTO {
        var id: Long? = item.id
        var quantity: Int = item.quantity
        var menuItem: String? = item.menuItem.name
        var orderId: Long? = item.order?.id
        var note: String? = item.note
        var customizations: MutableList<String> = mutableListOf()
        for (item in item.customizations) {
            customizations.add(item.name)
        }

        return OrderItemDTO(id, menuItem, orderId, quantity, customizations, note)
    }

    fun toEntity(item: OrderItemCreateDTO): OrderItem {
        val menuItem: MenuItem = menuItemService.getEntityById(item.menuItemId)

        val order: Order =
            orderRepository.findOrderById(item.orderID!!)
                .orElseThrow { throw OrderNotFoundException(item.orderID) }

        val customizations: MutableList<Customization> = mutableListOf()
        for (id in item.customizations) {
            customizations.add(customizationService.getEntityById(id))
        }

        val quantity: Int = item.quantity
        val note: String? = item.note


        return OrderItem(null, order, menuItem, quantity, customizations, note.toString())
    }
}