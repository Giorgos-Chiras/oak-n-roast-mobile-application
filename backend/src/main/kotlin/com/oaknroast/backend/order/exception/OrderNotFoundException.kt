package com.oaknroast.backend.order.exception

class OrderNotFoundException(id: Long) : RuntimeException("Order with id $id not found") {
}