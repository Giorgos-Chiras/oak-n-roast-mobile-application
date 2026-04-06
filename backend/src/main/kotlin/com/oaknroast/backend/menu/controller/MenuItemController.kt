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
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import java.net.URI

/**
 * Controller responsible for managing menu items in the system.
 *
 * This controller exposes both public and administrative endpoints for
 * retrieving, creating, updating, and managing menu items and their configurations.
 *
 * PUBLIC ENDPOINTS
 *
 * - GET /menu-items/{id}
 *      Retrieve a single menu item by its ID.
 *
 * - GET /menu-items/active
 *      Retrieve all active menu items.
 *      Optionally filter results by category.
 *
 *
 * ADMIN ENDPOINTS
 *
 * - GET /admin/menu-items
 *      Retrieve all menu items (active and inactive).
 *      Can optionally be filtered by category.
 *
 * - POST /admin/menu-items
 *      Create a new menu item.
 *      Accepts multipart/form-data:
 *          - menuItem: JSON payload
 *          - file: optional image
 *
 * - PUT /admin/menu-items/{id}
 *      Update an existing menu item.
 *      Only non-null fields are updated (partial update behavior).
 *
 * - DELETE /admin/menu-items/{id}
 *      Delete a menu item.
 *      If the item is referenced elsewhere, it will be marked inactive instead.
 *
 * - PUT /admin/menu-items/{id}/active
 *      Toggle active status (activate/deactivate).
 *
 * - PUT /admin/menu-items/{id}/customization/add/{customizationType}
 *      Add a customization type (e.g., SIZE, MILK) to a menu item.
 *
 * - PUT /admin/menu-items/{id}/customization/remove/{customizationType}
 *      Remove a customization type from a menu item.
 *
 *
 * GENERAL NOTES
 *
 * - Public endpoints return only active items
 * - Admin endpoints require proper authorization
 * - Image upload is optional; a default image is used if none is provided
 *
 */

@RestController
class MenuItemController(private val menuItemService: MenuItemService) {

    /**
     * Returns the response DTO of a menu item with provided id
     * or 404 not found if item doesn't exist
     */

    @PreAuthorize("hasAnyRole('CUSTOMER', 'CASHIER','ADMIN')")
    @GetMapping("/menu-items/{id}")
    fun getMenuItem(@PathVariable id: Long): ResponseEntity<MenuItemDTO> {
        return ResponseEntity.ok(menuItemService.getMenuItemById(id))
    }

    /**
     * ADMIN
     *  Returns a list of all menu items (active or inactive) for one category
     *  Or all items if category isn't specified

     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/menu-items")
    fun getAllMenuItemsByCategory(
        @RequestParam(required = false) category: String?
    ): ResponseEntity<List<MenuItemDTO>> {

        return if (category != null) {
            val normalizedCategory = category.trim().uppercase()
            ResponseEntity.ok(menuItemService.getMenuItemByCategory(normalizedCategory))
        } else {
            ResponseEntity.ok(menuItemService.getAllMenuItems())
        }
    }

    /**
     * Returns a list of all active menu items, filtered by category
     */
    @PreAuthorize("hasAnyRole('CUSTOMER','CASHIER', 'ADMIN')")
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


    /**
     * ADMIN
     * Creates an items by taking a Menu Item Create DTO body with an image
     * If no image is provided use default image
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admin/menu-items", consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    fun createMenuItem(
        @RequestPart("menuItem") dto: MenuItemCreateDTO,
        @RequestPart("file", required = false) file: MultipartFile?
    ): ResponseEntity<MenuItemDTO> {

        val createdMenuItem = menuItemService.createMenuItem(dto, file)

        val uri = URI.create("menu-items/${createdMenuItem.id}")
        return ResponseEntity.created(uri).body(createdMenuItem)
    }

    /**
     * ADMIN
     * Updated item of provided ID based on the Menu Item Update DTO Body
     * If a value in the DTO is null, it is skipped and not updated
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/admin/menu-items/{id}", consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    fun updateMenuItem(
        @PathVariable id: Long,
        @RequestPart("menuItem") dto: MenuItemUpdateDTO,
        @RequestPart("file", required = false) file: MultipartFile?
    ): ResponseEntity<MenuItemDTO> {
        val updatedMenuItem = menuItemService.updateMenuItem(id, dto, file)
        return ResponseEntity.ok(updatedMenuItem)
    }

    /**
     * ADMIN
     * Deletes a menu item if it is not referenced, otherwise mark as inactive
     */
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/admin/menu-items/{id}")
    fun deleteMenuItem(@PathVariable id: Long): ResponseEntity<Void> {
        menuItemService.deleteMenuItem(id)
        return ResponseEntity.noContent().build()
    }

    /**
     * ADMIN
     * Add customization type to a menu item
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/admin/menu-items/{id}/customization/add/{customizationType}")
    fun addCustomizationItem(
        @PathVariable id: Long,
        @PathVariable customizationType: String
    ): ResponseEntity<MenuItemDTO> {
        val normalizedCustomization = customizationType.trim().uppercase()

        val menuItemDTO: MenuItemDTO = menuItemService.addCustomization(id, normalizedCustomization)
        return ResponseEntity.ok(menuItemDTO)
    }


    /**
     * ADMIN
     * Remove customization type from a menu item
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/admin/menu-items/{id}/customization/remove/{customizationType}")
    fun removeCustomizationItem(
        @PathVariable id: Long,
        @PathVariable customizationType: String
    ): ResponseEntity<MenuItemDTO> {
        val normalizedCustomization = customizationType.trim().uppercase()

        val menuItemDTO: MenuItemDTO = menuItemService.removeCustomization(id, normalizedCustomization)
        return ResponseEntity.ok(menuItemDTO)
    }

    /**
     * ADMIN
     * Changes the active status of an item from active to inactive or vice versa
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/admin/menu-items/{id}/active")
    fun toggleActiveStatus(@PathVariable id: Long): ResponseEntity<MenuItemDTO> {
        val updatedItem = menuItemService.changeActiveStatus(id)
        return ResponseEntity.ok(updatedItem)
    }
}

/**
 * EXCEPTION HANDLER
 */
@ControllerAdvice
class MenuItemExceptionHandler {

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



