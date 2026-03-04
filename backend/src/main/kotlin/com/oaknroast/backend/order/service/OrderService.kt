package com.oaknroast.backend.order.service

import com.oaknroast.backend.order.DTO.OrderItemCreateDTO
import com.oaknroast.backend.order.DTO.OrderItemDTO
import com.oaknroast.backend.order.model.Order
import com.oaknroast.backend.order.model.OrderItem

interface OrderService {

      /** ORDER FUNCTIONS **/

      fun getEntityById(id: Long): Order;

      /** ORDER ITEM FUNCTIONS **/

      fun getItemEntityById(id: Long): OrderItem
      fun getOrderItemById(id: Long): OrderItemDTO
      fun getOrderItemsByOrderId(orderId: Long): List<OrderItemDTO>
      fun getAllOrderItems(): List<OrderItemDTO>
      fun createOrderItem(dto: OrderItemCreateDTO): OrderItemDTO;

}