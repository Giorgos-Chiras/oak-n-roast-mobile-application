package com.oaknroast.backend.order.repository

import com.oaknroast.backend.order.DTO.OrderItemDTO
import com.oaknroast.backend.order.model.Order
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.Optional

@Repository
interface OrderRepository : JpaRepository<Order, Long> {

    fun findOrderById(orderID: Long) : Optional<Order>;
    fun findOrderByUserId(userId: Long): MutableList<Order>;

}