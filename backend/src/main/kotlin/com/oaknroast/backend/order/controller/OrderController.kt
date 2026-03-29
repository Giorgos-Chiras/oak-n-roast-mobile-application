package com.oaknroast.backend.order.controller

import com.oaknroast.backend.order.exception.*
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice


/**
 * Controller responsible for managing orders and order items in the system.
 *
 * This controller exposes endpoints for retrieving, creating, and updating
 * orders, as well as managing individual order items.
 *
 *
 * ORDER ENDPOINTS
 *
 * - GET /orders/{id}
 *      Retrieve a single order by its ID.
 *
 * - GET /orders
 *      Retrieve all orders.
 *      Optionally filter by userId to get orders for a specific user.
 *
 * - POST /orders
 *      Create a new order.
 *      Returns the created order along with its location URI.
 *
 * - PUT /orders/{id}/{orderStatus}
 *      Update the status of an existing order.
 *
 *
 * ORDER ITEM ENDPOINTS
 *
 * - GET /orders/items/{id}
 *      Retrieve a single order item by its ID.
 *
 * - GET /orders/items
 *      Retrieve all order items.
 *      Optionally filter by orderID to get items belonging to a specific order.
 *
 * - POST /admin/orders/items
 *      Create a new order item.
 *      Returns the created order item along with its location URI.
 *
 *
 * ERROR HANDLING
 *
 * - Returns 404 NOT FOUND when an order is not found.
 *
 *
 * GENERAL NOTES
 *
 * - Order creation and updates are handled via DTOs.
 * - Admin endpoint is used for creating order items.
 * - Optional query parameters allow flexible filtering of results.
 *
 */

@RestControllerAdvice
class OrderExceptionHandler {

    @ExceptionHandler(OrderNotFoundException::class)
    fun handleOrderNotFound(ex: OrderNotFoundException): ResponseEntity<String> {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(ex.message ?: "Order not found")
    }

    @ExceptionHandler(InvalidOrderDataException::class)
    fun handleInvalidOrderDataException(ex: InvalidOrderDataException): ResponseEntity<String> {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(ex.message ?: "Invalid order data")
    }

    @ExceptionHandler(OrderItemNotFoundException::class)
    fun handleOrderItemNotFound(ex: OrderItemNotFoundException): ResponseEntity<String> {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(ex.message ?: "Order item not found")
    }

    @ExceptionHandler(InvalidOrderItemDataException::class)
    fun handleInvalidOrderItemDataException(ex: InvalidOrderItemDataException): ResponseEntity<String> {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(ex.message ?: "Invalid order item data")
    }

    @ExceptionHandler(InvalidStatusException::class)
    fun handleInvalidStatusException(ex: InvalidStatusException): ResponseEntity<String> {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(ex.message ?: "Invalid Status")
    }

    @ExceptionHandler(InvalidPickupTimeException::class)
    fun handleInvalidPickupTimeException(ex: InvalidPickupTimeException): ResponseEntity<String> {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(ex.message)
    }
}