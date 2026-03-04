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
import org.springframework.web.bind.annotation.*
import java.net.URI

@RestController
class CustomizationController(
    private val service: CustomizationService
) {

    @GetMapping("/customizations/{id}")
    fun getCustomizationById(@PathVariable id: Long): ResponseEntity<CustomizationDTO> {
        return ResponseEntity.ok(service.getCustomizationById(id))
    }

    @GetMapping("/customizations")
    fun getCustomizations(
        @RequestParam(required = false) type: String?
    ): ResponseEntity<List<CustomizationDTO>> {

        if (type == null || type.isEmpty()) {
            return ResponseEntity.ok(service.getAllCustomizations())
        } else {
            return ResponseEntity.ok(service.getCustomizationsByType(type))
        }
    }

    @GetMapping("/customizations/active")
    fun getActiveCustomizations(
        @RequestParam(required = false) type: String?
    ): ResponseEntity<List<CustomizationDTO>> {

        if (type == null || type.isEmpty()) {
            return ResponseEntity.ok(service.getAllActiveCustomizations())
        } else {
            return ResponseEntity.ok(service.getActiveCustomizationsByType(type))
        }
    }

    @PostMapping("/customizations")
    fun addCustomization(@RequestBody dto: CustomizationCreateDTO):
            ResponseEntity<CustomizationDTO> {

        val createdCustomization: CustomizationDTO = service.addCustomization(dto)

        val uri = URI.create("/customizations/${createdCustomization.id}")


        return ResponseEntity
            .created(uri)
            .body(createdCustomization)
    }

    @PutMapping("/customizations/{id}")
    fun updateCustomizationById(
        @PathVariable id: Long,
        @RequestBody dto: CustomizationUpdateDTO
    ): ResponseEntity<CustomizationDTO> {

        var updatedItem : CustomizationDTO = service.updateCustomization(id, dto)
        return ResponseEntity.ok(updatedItem)

    }

    @PutMapping("/customizations/{id}/active")
    fun updateCustomizationActiveStatus(
        @PathVariable id: Long,
    ): ResponseEntity<CustomizationDTO> {

        var updatedItem : CustomizationDTO = service.changeActiveStatus(id)
        return ResponseEntity.ok(updatedItem)
    }

    @DeleteMapping("/customizations/{id}")
    fun deleteMenuItem(@PathVariable id: Long): ResponseEntity<Void> {
        service.deleteCustomization(id)
        return ResponseEntity.noContent().build()
    }
    @ControllerAdvice
    class TaskExceptionHandler {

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
                .body(ex.message ?: "Invalid customization type")
        }
    }
}