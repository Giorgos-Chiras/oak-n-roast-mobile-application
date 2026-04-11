package com.oaknroast.backend.savedOrder.controller


import OrderDTO
import com.oaknroast.backend.savedOrder.DTO.CreateSavedOrderRequest
import com.oaknroast.backend.savedOrder.DTO.SavedOrderDto
import com.oaknroast.backend.savedOrder.exception.InvalidSavedOrderNameException
import com.oaknroast.backend.savedOrder.exception.SavedOrderNotFoundException
import com.oaknroast.backend.savedOrder.service.SavedOrderService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*
import org.springframework.web.servlet.support.ServletUriComponentsBuilder.fromCurrentRequest
import java.time.LocalDateTime

/**
 * Controller responsible for managing saved orders in the system.
 *
 * This controller exposes endpoints for retrieving, creating, reordering,
 * and deleting saved orders.
 *
 * USER ENDPOINTS
 *
 * - GET /saved-orders/{id}
 *      Retrieve a single saved order by its ID.
 *
 * - GET /saved-orders
 *      Retrieve saved orders.
 *      Optionally filter results by user ID.
 *
 * - POST /saved-orders
 *      Create a new saved order.
 *
 * - POST /saved-orders/{id}/reorder
 *      Create a new order based on an existing saved order.
 *      Optionally accepts a pickup time.
 *
 * - DELETE /saved-orders/{id}
 *      Delete a saved order by its ID.
 *
 *
 * GENERAL NOTES
 *
 * - Saved orders should be scoped to the currently authenticated user
 * - Reordering creates a new order from a previously saved order
 *
 */

@RestController
@RequestMapping("/saved-orders")
class SavedOrderController(
    private val service: SavedOrderService
) {

    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping("/{id}")
    fun getSavedOrder(@PathVariable id: Long): ResponseEntity<SavedOrderDto> {
        val dto = service.getSavedOrderById(id)
        return ResponseEntity.ok(dto)
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping
    fun getSavedOrders(
        @RequestParam(required = false) userId: Long?
    ): ResponseEntity<List<SavedOrderDto>> {
        val dtos = service.getSavedOrdersByUserId(userId)
        return ResponseEntity.ok(dtos)
    }


    @PreAuthorize("hasRole('CUSTOMER')")
    @PostMapping
    fun createSavedOrder(
        @RequestBody request: CreateSavedOrderRequest
    ): ResponseEntity<SavedOrderDto> {
        val saved = service.createSavedOrder(request)
        val uri = fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(saved.id)
            .toUri()
        return ResponseEntity.created(uri).body(saved)
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @PostMapping("/{id}/reorder")
    fun reorderSavedOrder(
        @PathVariable id: Long,
        @RequestParam(required = false) pickupTime: LocalDateTime?
    ): ResponseEntity<OrderDTO> {
        val newOrder = service.reorderFromSaved(id, pickupTime)
        return ResponseEntity.ok(newOrder)
    }

    @PreAuthorize("hasRole('CUSTOMER')")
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