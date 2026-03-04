package com.oaknroast.backend.order.exception

class OrderItemNotFoundException(id: Long) : RuntimeException("Order Item with id $id not found") {
}