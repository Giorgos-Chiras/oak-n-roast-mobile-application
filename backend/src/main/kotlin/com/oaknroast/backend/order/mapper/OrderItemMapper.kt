package com.oaknroast.backend.order.mapper

import com.oaknroast.backend.customization.model.Customization
import com.oaknroast.backend.customization.service.CustomizationService
import com.oaknroast.backend.menu.model.MenuItem
import com.oaknroast.backend.menu.service.MenuItemService
import com.oaknroast.backend.order.DTO.OrderItemCreateDTO
import com.oaknroast.backend.order.DTO.OrderItemDTO
import com.oaknroast.backend.order.model.OrderItem
import com.oaknroast.backend.order.repository.OrderRepository
import org.springframework.stereotype.Service
import java.math.BigDecimal

@Service
class OrderItemMapper(
    private val menuItemService: MenuItemService,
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
        var price: BigDecimal? = item.price
        val imagePath: String? = item.menuItem.imagePath


        return OrderItemDTO(id, menuItem, orderId, quantity, customizations, note,price,imagePath)
    }

    fun toEntity(item: OrderItemCreateDTO): OrderItem {
        val menuItem: MenuItem = menuItemService.getEntityById(item.menuItemId)


        val customizations: MutableList<Customization> = mutableListOf()
        for (id in item.customizations) {
            customizations.add(customizationService.getEntityById(id))
        }

        val quantity: Int = item.quantity
        val note: String? = item.note

        var totalAmount: BigDecimal = BigDecimal.ZERO
        val itemPrice: BigDecimal = menuItem.basePrice
        var customizationPrice: BigDecimal = BigDecimal.ZERO

        for (customization in customizations) {
            customizationPrice+=customization.price
        }

        totalAmount = itemPrice * BigDecimal(quantity) + customizationPrice * BigDecimal(quantity)


        return OrderItem(null, null, menuItem, quantity, customizations, note.toString(),totalAmount)
    }
}