package com.oaknroast.backend.savedOrder.controller


import OrderDTO
import com.oaknroast.backend.savedOrder.DTO.SavedOrderDto
import com.oaknroast.backend.savedOrder.DTO.CreateSavedOrderRequest
import com.oaknroast.backend.savedOrder.exception.InvalidSavedOrderNameException
import com.oaknroast.backend.savedOrder.exception.SavedOrderNotFoundException
import com.oaknroast.backend.savedOrder.service.SavedOrderService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.servlet.support.ServletUriComponentsBuilder
import org.springframework.web.servlet.support.ServletUriComponentsBuilder.fromCurrentRequest
import java.time.LocalDateTime

@RestController
@RequestMapping("/saved-orders")
class SavedOrderController(
    private val service: SavedOrderService
) {

    @GetMapping("/{id}")
    fun getSavedOrder(@PathVariable id: Long): ResponseEntity<SavedOrderDto> {
        val dto = service.getSavedOrderById(id)
        return ResponseEntity.ok(dto)
    }

    @GetMapping
    fun getSavedOrders(
        @RequestParam(required = false) userId: Long?
    ): ResponseEntity<List<SavedOrderDto>> {
        val dtos = service.getSavedOrdersByUserId(userId)
        return ResponseEntity.ok(dtos)
    }

    //TODO: Change user id to current user
    @PostMapping
    fun createSavedOrder(
        @RequestBody request: CreateSavedOrderRequest
    ): ResponseEntity<SavedOrderDto> {
        val saved = service.createSavedOrder(request)
        val uri = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(saved.id)
            .toUri()
        return ResponseEntity.created(uri).body(saved)
    }

    @PostMapping("/{id}/reorder")
    fun reorderSavedOrder(
        @PathVariable id: Long,
        @RequestParam(required = false) pickupTime: LocalDateTime?
    ): ResponseEntity<OrderDTO> {
        val newOrder = service.reorderFromSaved(id, pickupTime)
        return ResponseEntity.ok(newOrder)
    }

    @DeleteMapping("/{id}")
    fun deleteSavedOrder(@PathVariable id: Long): ResponseEntity<Void> {
        service.deleteSavedOrder(id)
        return ResponseEntity.noContent().build()
    }

    @ExceptionHandler(SavedOrderNotFoundException::class)
    fun handleSavedOrderNotFound(ex: SavedOrderNotFoundException): ResponseEntity<String> {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.message)
    }

    @ExceptionHandler(InvalidSavedOrderNameException::class)
    fun handleInvalidSavedOrderNameException(ex: InvalidSavedOrderNameException): ResponseEntity<String> {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.message)
    }
}