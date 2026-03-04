package com.oaknroast.backend.order.mapper

import OrderDTO
import com.oaknroast.backend.order.DTO.OrderItemDTO
import com.oaknroast.backend.order.enums.OrderStatus
import com.oaknroast.backend.order.model.Order
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.time.LocalDateTime

@Service
class OrderMapper(
    private val orderItemMapper: OrderItemMapper
) {

    fun toDTO(order: Order): OrderDTO {

        val id: Long? = order.id
        val totalAmount: BigDecimal? = order.totalAmount
        val finalAmount: BigDecimal? = order.finalAmount
        val status: OrderStatus? = order.orderStatus
        val createdAt: LocalDateTime? = order.createdAt
        val pickupTime: LocalDateTime? = order.pickupTime
        val items: MutableList<OrderItemDTO> =mutableListOf<OrderItemDTO>()

        val orderItems = order.items
        if (orderItems != null) {
            for (item in orderItems) {
                items.add(orderItemMapper.toDTO(item))
            }
        }
        return OrderDTO(id,totalAmount,finalAmount,status,createdAt,pickupTime,items)
    }
}