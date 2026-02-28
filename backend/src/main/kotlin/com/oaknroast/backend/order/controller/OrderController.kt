package com.oaknroast.backend.order.controller

import OrderDTO
import com.oaknroast.backend.order.exception.OrderNotFoundException
import com.oaknroast.backend.order.mapper.OrderMapper
import com.oaknroast.backend.order.service.OrderServiceImp
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*


@RestController
class OrderController(private val orderService: OrderServiceImp, private val orderMapper: OrderMapper) {

    @GetMapping("/orders/{id}")
    fun getOrder(@PathVariable id: Long): ResponseEntity<OrderDTO> {
        val orderEntity = orderService.getOrderById(id)
        val orderDto = orderMapper.toDTO(orderEntity)
        return ResponseEntity.ok(orderDto)
    }

//    @PostMapping("/orders")
//    fun postOrder(@RequestBody orderDTO: OrderDTO): ResponseEntity<OrderDTO> {
//
//    }

    @ControllerAdvice
    class TaskExceptionHandler {
        @ExceptionHandler(OrderNotFoundException::class)
        fun handleOrderNotFound(ex: OrderNotFoundException?): ResponseEntity<String?> {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build<String?>()
        }

    }
}