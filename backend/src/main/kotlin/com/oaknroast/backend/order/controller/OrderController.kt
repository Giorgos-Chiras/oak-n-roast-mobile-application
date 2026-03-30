package com.oaknroast.backend.order.controller

import OrderDTO
import com.oaknroast.backend.order.DTO.OrderCreateDTO
import com.oaknroast.backend.order.DTO.OrderItemCreateDTO
import com.oaknroast.backend.order.DTO.OrderItemDTO
import com.oaknroast.backend.order.exception.*
import com.oaknroast.backend.order.service.OrderService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*
import org.springframework.web.servlet.support.ServletUriComponentsBuilder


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

@RestController
class OrderController(
    private val service: OrderService,
) {

    //TODO: Verify ownership if customer
    @GetMapping("/orders/{id}")
    @PreAuthorize("hasAnyRole('CUSTOMER','CASHIER', 'ADMIN')")
    fun getOrder(@PathVariable id: Long): ResponseEntity<OrderDTO> {
        return ResponseEntity.ok(service.getOrderById(id))
    }

    //TODO: User can only get own orders
    @GetMapping("/orders")
    @PreAuthorize("hasAnyRole('CUSTOMER','CASHIER', 'ADMIN')")
    fun getOrders(
        @RequestParam(required = false) userId: Long?
    ): ResponseEntity<List<OrderDTO>> {
        val orders = if (userId != null) {
            service.getOrdersByUserId(userId)
        } else {
            service.getAllOrders()
        }
        return ResponseEntity.ok(orders)
    }

    @PostMapping("/orders")
    @PreAuthorize("hasRole('CUSTOMER')")
    fun createOrder(@RequestBody orderDTO: OrderCreateDTO): ResponseEntity<OrderDTO> {
        val savedOrder = service.createOrder(orderDTO)
        val uri = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(savedOrder.id)
            .toUri()
        return ResponseEntity.created(uri).body(savedOrder)
    }

    //TODO: Verification (customer can only cancel own order)
    @PutMapping("/orders/{id}/{orderStatus}")
    @PreAuthorize("hasAnyRole('CUSTOMER','CASHIER', 'ADMIN')")
    fun updateOrderStatus(
        @PathVariable id: Long,
        @PathVariable orderStatus: String
    ): ResponseEntity<OrderDTO?> {
        return ResponseEntity.ok(service.changeOrderStatus(id, orderStatus))
    }

    @GetMapping("/orders/items/{id}")
    @PreAuthorize("hasAnyRole('CASHIER', 'ADMIN')")
    fun getOrderItem(@PathVariable id: Long): ResponseEntity<OrderItemDTO> {
        return ResponseEntity.ok(service.getOrderItemById(id))
    }

    @GetMapping("/orders/items")
    @PreAuthorize("hasAnyRole('CASHIER', 'ADMIN')")
    fun getAllOrderItems(
        @RequestParam(required = false) orderID: Long?
    ): ResponseEntity<List<OrderItemDTO>> {
        return if (orderID != null) {
            ResponseEntity.ok(service.getOrderItemsByOrderId(orderID))
        } else {
            ResponseEntity.ok(service.getAllOrderItems())
        }
    }

    @PostMapping("/admin/orders/items")
    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN')")
    fun createOrderItem(
        @RequestBody orderItemCreateDTO: OrderItemCreateDTO
    ): ResponseEntity<OrderItemDTO> {
        val savedItem = service.createOrderItem(orderItemCreateDTO)
        val uri = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(savedItem.id)
            .toUri()
        return ResponseEntity.created(uri).body(savedItem)
    }
}

//EXCEPTIONS
@ControllerAdvice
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
