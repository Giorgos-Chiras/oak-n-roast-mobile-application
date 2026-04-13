package com.oaknroast.backend.order.repository

import com.oaknroast.backend.order.enums.OrderStatus
import com.oaknroast.backend.order.model.Order
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.*

@Repository
interface OrderRepository : JpaRepository<Order, Long> {

    fun findOrderById(orderID: Long) : Optional<Order>;
    fun findOrderByUserId(userId: Long): MutableList<Order>;
    fun findByOrderStatus(status: OrderStatus): MutableList<Order>;
    fun findByOrderStatusAndUserId(orderStatus: OrderStatus, userId: Long): MutableList<Order>;
    fun existsByUserIdAndOrderStatusNotIn(userId: Long, statuses: Collection<OrderStatus>): Boolean

}