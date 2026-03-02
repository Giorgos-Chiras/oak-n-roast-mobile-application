package com.oaknroast.backend.order.mapper

import com.oaknroast.backend.customization.model.Customization
import com.oaknroast.backend.order.DTO.OrderItemDTO
import com.oaknroast.backend.order.model.OrderItem
import org.springframework.stereotype.Service

@Service
class OrderItemMapper {

     fun toDTO(item: OrderItem): OrderItemDTO {
        var id: Long? = item.id
        var quantity: Int = item.quantity
        var menuItem: Long? = item.menuItem.id
        var customizations: MutableList<Customization> = item.customizations

        return OrderItemDTO(id,menuItem,quantity,customizations)
    }

//    fun toEntity(item: OrderItemCreateDTO): OrderItem {
//        val menuItemID: Long = item.menuItemId
//        val quantity: Int = item.quantity
//        val customizations: List<CustomizationOption> = item.customizations
//        val note: String? = item.note
//
//
//        return OrderItem(null,null,menuItemID,quantity,customizations, note.toString())
//    }
}