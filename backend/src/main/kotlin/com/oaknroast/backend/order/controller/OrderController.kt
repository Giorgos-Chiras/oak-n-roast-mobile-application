package com.oaknroast.backend.order.controller

import OrderDTO
import com.oaknroast.backend.order.DTO.OrderCreateDTO
import com.oaknroast.backend.order.DTO.OrderItemCreateDTO
import com.oaknroast.backend.order.DTO.OrderItemDTO
import com.oaknroast.backend.order.exception.InvalidOrderDataException
import com.oaknroast.backend.order.exception.InvalidOrderItemDataException
import com.oaknroast.backend.order.exception.InvalidPickupTimeException
import com.oaknroast.backend.order.exception.InvalidStatusException
import com.oaknroast.backend.order.exception.OrderItemNotFoundException
import com.oaknroast.backend.order.exception.OrderNotFoundException
import com.oaknroast.backend.order.mapper.OrderMapper
import com.oaknroast.backend.order.service.OrderService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.servlet.support.ServletUriComponentsBuilder


@RestController
class OrderController(
    private val service: OrderService,
    private val mapper: OrderMapper
) {

    @GetMapping("/orders/{id}")
    fun getOrder(@PathVariable id: Long): ResponseEntity<OrderDTO> {

        val orderDto = service.getOrderById(id)
        return ResponseEntity.ok(orderDto)
    }

    @GetMapping("/orders")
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
    fun createOrder(@RequestBody orderDTO: OrderCreateDTO): ResponseEntity<OrderDTO> {
        val savedOrder: OrderDTO = service.createOrder(orderDTO)

        val uri = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(savedOrder.id)
            .toUri()

        return ResponseEntity.created(uri).body(savedOrder)
    }

    @PutMapping("/orders/{id}/{orderStatus}")
    fun updateOrderStatus(@PathVariable id:Long, @PathVariable orderStatus: String): ResponseEntity<OrderDTO?> {
        val updatedOrder = service.changeOrderStatus(id, orderStatus)
        return  ResponseEntity.ok(updatedOrder)
    }


//ORDER ITEM CONTROLLER FUNCTIONS

    @GetMapping("/orders/items/{id}")
    fun getOrderItem(@PathVariable id: Long): ResponseEntity<OrderItemDTO> {
        return ResponseEntity.ok(service.getOrderItemById(id))
    }

    @GetMapping("/orders/items")
    fun getAllOrderItems(
        @RequestParam(required = false) orderID: Long?
    ): ResponseEntity<List<OrderItemDTO>> {

        return if (orderID != null) {
            ResponseEntity.ok(service.getOrderItemsByOrderId(orderID))
        } else {
            ResponseEntity.ok(service.getAllOrderItems())
        }
    }

    @PostMapping("/orders/items")
    fun createOrderItem(
        @RequestBody orderItemCreateDTO: OrderItemCreateDTO
    ): ResponseEntity<OrderItemDTO> {
        val savedItem: OrderItemDTO = service.createOrderItem(orderItemCreateDTO)

        val uri = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(savedItem.id)
            .toUri()

        return ResponseEntity.created(uri).body(savedItem)
    }

    //EXCEPTIONS
    @ControllerAdvice
    class TaskExceptionHandler {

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
}