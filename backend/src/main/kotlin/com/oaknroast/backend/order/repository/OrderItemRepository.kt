package com.oaknroast.backend.order.repository

import com.oaknroast.backend.menu.model.MenuItem
import com.oaknroast.backend.order.model.OrderItem
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.*

@Repository
interface OrderItemRepository :  JpaRepository<OrderItem, Long>{

    fun findOrderItemById(orderID: Long): Optional<OrderItem>
    fun findOrderItemsByOrderId(orderId: Long): List<OrderItem>
    fun existsOrderItemByMenuItem(menuItem: MenuItem): Boolean
}