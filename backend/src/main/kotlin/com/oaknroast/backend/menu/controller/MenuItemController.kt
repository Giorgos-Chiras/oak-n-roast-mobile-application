package com.oaknroast.backend.menu.controller

import com.oaknroast.backend.menu.DTO.MenuItemCreateDTO
import com.oaknroast.backend.menu.DTO.MenuItemDTO
import com.oaknroast.backend.menu.DTO.MenuItemUpdateDTO
import com.oaknroast.backend.menu.exception.InactiveMenuItemException
import com.oaknroast.backend.menu.exception.InvalidCategoryException
import com.oaknroast.backend.menu.exception.InvalidMenuItemException
import com.oaknroast.backend.menu.exception.MenuItemNotFoundException
import com.oaknroast.backend.menu.service.MenuItemService
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import java.net.URI

@RestController
class MenuItemController(private val menuItemService: MenuItemService) {

    @GetMapping("/menu-items/{id}")
    fun getMenuItem(@PathVariable id: Long): ResponseEntity<MenuItemDTO> {
        return ResponseEntity.ok(menuItemService.getMenuItemById(id))
    }

    @GetMapping("/menu-items")
    fun getAllMenuItems(
        @RequestParam(required = false) category: String?
    ): ResponseEntity<List<MenuItemDTO>> {

        return if (category != null) {
            val normalizedCategory = category.trim().uppercase()
            ResponseEntity.ok(menuItemService.getMenuItemByCategory(normalizedCategory))
        } else {
            ResponseEntity.ok(menuItemService.getAllMenuItems())
        }
    }

    @GetMapping("/menu-items/active")
    fun getAllActiveMenuItems(
        @RequestParam(required = false) category: String?
    ): ResponseEntity<List<MenuItemDTO>> {

        return if (category != null) {
            val normalizedCategory = category.trim().uppercase()
            ResponseEntity.ok(menuItemService.getActiveMenuItemByCategory(normalizedCategory))
        } else {
            ResponseEntity.ok(menuItemService.getAllActiveMenuItems())
        }
    }

    @PostMapping("/menu-items", consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    fun createMenuItem(
        @RequestPart("menuItem") dto: MenuItemCreateDTO,
        @RequestPart("file",required = false) file: MultipartFile?
    ): ResponseEntity<MenuItemDTO> {

        val createdMenuItem = menuItemService.createMenuItem(dto, file)

        val uri = URI.create("/menu/items/${createdMenuItem.id}")
        return ResponseEntity.created(uri).body(createdMenuItem)
    }

    @PutMapping("/menu-items/{id}")
    fun updateMenuItem(
        @PathVariable id: Long,
        @RequestBody dto: MenuItemUpdateDTO
    ): ResponseEntity<MenuItemDTO> {
        val updatedMenuItem = menuItemService.updateMenuItem(id, dto)
        return ResponseEntity.ok(updatedMenuItem)

    }

    @DeleteMapping("/menu-items/{id}")
    fun deleteMenuItem(@PathVariable id: Long): ResponseEntity<Void> {
        menuItemService.deleteMenuItem(id)
        return ResponseEntity.noContent().build()
    }

    @PutMapping("/menu-items/{id}/customization/add/{customizationType}")
    fun addCustomizationItem(
        @PathVariable id: Long,
        @PathVariable customizationType: String
    ): ResponseEntity<MenuItemDTO> {
        val normalizedCustomization = customizationType.trim().uppercase()

        val menuItemDTO: MenuItemDTO = menuItemService.addCustomization(id, normalizedCustomization)
        return ResponseEntity.ok(menuItemDTO)
    }

    @PutMapping("/menu-items/{id}/customization/remove/{customizationType}")
    fun removeCustomizationItem(
        @PathVariable id: Long,
        @PathVariable customizationType: String
    ): ResponseEntity<MenuItemDTO> {
        val normalizedCustomization = customizationType.trim().uppercase()

        val menuItemDTO: MenuItemDTO = menuItemService.removeCustomization(id, normalizedCustomization)
        return ResponseEntity.ok(menuItemDTO)
    }

    @PutMapping("/menu-items/{id}/active")
    fun toggleActiveStatus(@PathVariable id: Long): ResponseEntity<MenuItemDTO> {
        val updatedItem = menuItemService.changeActiveStatus(id)
        return ResponseEntity.ok(updatedItem)
    }
}

@ControllerAdvice
class TaskExceptionHandler {

    @ExceptionHandler(MenuItemNotFoundException::class)
    fun handleMenuItemNotFound(ex: MenuItemNotFoundException): ResponseEntity<String> {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(ex.message ?: "Menu item not found")
    }

    @ExceptionHandler(InvalidMenuItemException::class)
    fun handleInvalidMenuItem(ex: InvalidMenuItemException): ResponseEntity<String> {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(ex.message ?: "Invalid menu item")
    }

    @ExceptionHandler(InvalidCategoryException::class)
    fun handleInvalidCategory(ex: InvalidCategoryException): ResponseEntity<String> {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(ex.message ?: "Invalid category")
    }

    @ExceptionHandler(InactiveMenuItemException::class)
    fun handleInactiveMenuItemException(ex: InactiveMenuItemException): ResponseEntity<String> {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(ex.message ?: "Inactive Item")
    }
}





