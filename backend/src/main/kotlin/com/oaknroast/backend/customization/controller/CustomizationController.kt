package com.oaknroast.backend.customization.controller

import com.oaknroast.backend.customization.DTO.CustomizationCreateDTO
import com.oaknroast.backend.customization.DTO.CustomizationDTO
import com.oaknroast.backend.customization.DTO.CustomizationUpdateDTO
import com.oaknroast.backend.customization.exception.CustomizationNotFoundException
import com.oaknroast.backend.customization.exception.InactiveCustomizationException
import com.oaknroast.backend.customization.exception.InvalidCustomizationDataException
import com.oaknroast.backend.customization.exception.InvalidCustomizationTypeException
import com.oaknroast.backend.customization.service.CustomizationService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*
import java.net.URI

/**
 * Controller responsible for managing customizations in the system.
 *
 * This controller exposes both public and administrative endpoints for
 * retrieving, creating, updating, and managing customization entities.
 *
 * PUBLIC ENDPOINTS
 *
 * - GET /customizations/{id}
 *      Retrieve a single customization by its ID.
 *
 * - GET /customizations
 *      Retrieve all active customizations.
 *      Optionally filter results by type.
 *
 *
 * ADMIN ENDPOINTS
 *
 * - GET /admin/customizations
 *      Retrieve all customizations (active and inactive).
 *      Can optionally be filtered by type.
 *
 * - POST /admin/customizations
 *      Create a new customization.
 *
 * - PUT /admin/customizations/{id}
 *      Update an existing customization.
 *
 * - PUT /admin/customizations/{id}/active
 *      Toggle active status (activate/deactivate).
 *
 * - DELETE /admin/customizations/{id}
 *      Delete a customization.
 *
 *
 * GENERAL NOTES
 *
 * - Public endpoints return only active customizations
 * - Admin endpoints require proper authorization
 *
 */

@RestController
class CustomizationController(
    private val service: CustomizationService
) {

    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    @GetMapping("/customizations/{id}")
    fun getCustomizationById(@PathVariable id: Long): ResponseEntity<CustomizationDTO> {
        return ResponseEntity.ok(service.getCustomizationById(id))
    }

    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    @GetMapping("/customizations")
    fun getActiveCustomizations(
        @RequestParam(required = false) type: String?
    ): ResponseEntity<List<CustomizationDTO>> {

        if (type == null || type.isEmpty()) {
            return ResponseEntity.ok(service.getAllActiveCustomizations())
        } else {
            return ResponseEntity.ok(service.getActiveCustomizationsByType(type))
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("admin/customizations")
    fun getCustomizations(
        @RequestParam(required = false) type: String?
    ): ResponseEntity<List<CustomizationDTO>> {

        if (type == null || type.isEmpty()) {
            return ResponseEntity.ok(service.getAllCustomizations())
        } else {
            return ResponseEntity.ok(service.getCustomizationsByType(type))
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admin/customizations")
    fun createCustomization(@RequestBody dto: CustomizationCreateDTO):
            ResponseEntity<CustomizationDTO> {

        val createdCustomization: CustomizationDTO = service.addCustomization(dto)

        val uri = URI.create("/customizations/${createdCustomization.id}")

        return ResponseEntity
            .created(uri)
            .body(createdCustomization)
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/admin/customizations/{id}")
    fun updateCustomization(
        @PathVariable id: Long,
        @RequestBody dto: CustomizationUpdateDTO
    ): ResponseEntity<CustomizationDTO> {

        var updatedItem : CustomizationDTO = service.updateCustomization(id, dto)
        return ResponseEntity.ok(updatedItem)

    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/admin/customizations/{id}/active")
    fun updateCustomizationActiveStatus(
        @PathVariable id: Long,
    ): ResponseEntity<CustomizationDTO> {

        var updatedItem : CustomizationDTO = service.changeActiveStatus(id)
        return ResponseEntity.ok(updatedItem)
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/admin/customizations/{id}")
    fun deleteMenuItem(@PathVariable id: Long): ResponseEntity<Void> {
        service.deleteCustomization(id)
        return ResponseEntity.noContent().build()
    }
}

@RestControllerAdvice
class CustomizationExceptionHandler {

    @ExceptionHandler(CustomizationNotFoundException::class)
    fun handleCustomizationNotFound(ex: CustomizationNotFoundException): ResponseEntity<String> {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(ex.message ?: "Customization not found")
    }

    @ExceptionHandler(InvalidCustomizationDataException::class)
    fun handleInvalidCustomization(ex: InvalidCustomizationDataException): ResponseEntity<String> {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(ex.message ?: "Invalid customization data")
    }

    @ExceptionHandler(InvalidCustomizationTypeException::class)
    fun handleInvalidCustomizationType(ex: InvalidCustomizationTypeException): ResponseEntity<String> {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(ex.message ?: "Invalid customization type")
    }

    @ExceptionHandler(InactiveCustomizationException::class)
    fun handleInactiveCustomizationException(ex: InactiveCustomizationException): ResponseEntity<String> {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(ex.message ?: "Inactive customization")
    }
}