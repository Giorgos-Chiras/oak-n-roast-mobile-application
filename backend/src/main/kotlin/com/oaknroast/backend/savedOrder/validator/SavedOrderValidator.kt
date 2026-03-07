package com.oaknroast.backend.savedOrder.validator

import com.oaknroast.backend.savedOrder.exception.InvalidSavedOrderNameException
import org.springframework.stereotype.Service


import com.oaknroast.backend.order.exception.OrderNotFoundException
import com.oaknroast.backend.order.model.Order
import com.oaknroast.backend.order.repository.OrderRepository

@Service
class SavedOrderValidator(
    private val orderRepository: OrderRepository
) {

    fun validateOrderExists(orderId: Long): Order {
        return orderRepository.findById(orderId)
            .orElseThrow { OrderNotFoundException(orderId) }
    }



    fun validateName(name: String) {
        if (name.isBlank()) {
            throw InvalidSavedOrderNameException("Saved order name cannot be blank")
        }
        if (name.length > 30) {
            throw InvalidSavedOrderNameException("Saved order name must not exceed 30 characters")
        }
    }

    fun validateSavedOrder(orderId: Long,name: String) {
        validateOrderExists(orderId)
        validateName(name)
    }
}