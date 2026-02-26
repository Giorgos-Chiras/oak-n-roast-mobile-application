package com.oaknroast.backend.order.mapper

import com.oaknroast.backend.customization.model.CustomizationOption
import com.oaknroast.backend.menu.model.MenuItem
import com.oaknroast.backend.order.DTO.OrderItemDTO
import org.springframework.stereotype.Service

@Service
class OrderItemMapper {

     fun toDTO(item: com.oaknroast.backend.order.model.OrderItem): OrderItemDTO {
        var id: Long? = item.id
        var quantity: Int = item.quantity
        var menuItem: Long? = item.menuItem?.id
        var customizations: MutableList<CustomizationOption> = item.customizations

        return OrderItemDTO(id,menuItem,quantity,customizations)
    }
}