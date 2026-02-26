package com.oaknroast.backend.order.service

import com.oaknroast.backend.order.exception.OrderNotFoundException
import com.oaknroast.backend.order.model.Order
import com.oaknroast.backend.order.repository.OrderRepository
import org.springframework.stereotype.Service

@Service
class OrderServiceImp
    (private val orderRepository: OrderRepository) : OrderService {


    override fun getOrderById(id: Long): Order {

        return orderRepository.findOrderById(id)
            .orElseThrow{OrderNotFoundException("Order with ID $id not found") }
    }
}