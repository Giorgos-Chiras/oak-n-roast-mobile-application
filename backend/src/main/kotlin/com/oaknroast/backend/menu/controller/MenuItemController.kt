package com.oaknroast.backend.menu.controller

import com.oaknroast.backend.menu.DTO.MenuItemCreateDTO
import com.oaknroast.backend.menu.DTO.MenuItemDTO
import com.oaknroast.backend.menu.exception.InvalidMenuItemException
import com.oaknroast.backend.menu.exception.MenuItemNotFoundException
import com.oaknroast.backend.menu.service.MenuItemService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.net.URI

@RestController
class MenuItemController(private val menuItemService: MenuItemService) {

    @GetMapping("/menu/items/{id}")
    fun getMenuItem(@PathVariable id: Long): ResponseEntity<MenuItemDTO> {
        return ResponseEntity.ok(menuItemService.getMenuItemById(id))
    }

    @PostMapping("/menu/items")
    fun createMenuItem(
        @RequestBody dto: MenuItemCreateDTO
    ): ResponseEntity<MenuItemDTO> {
        val createdMenuItem = menuItemService.createMenuItem(dto)
        val uri = URI.create("/menu/items/${createdMenuItem.id}")
        return ResponseEntity.created(uri).body(createdMenuItem)
    }
}


@ControllerAdvice

class TaskExceptionHandler {
    @ExceptionHandler(MenuItemNotFoundException::class)
    fun handleOrderNotFound(ex: MenuItemNotFoundException?): ResponseEntity<String?> {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build<String?>()
    }

    @ExceptionHandler(InvalidMenuItemException::class)
    fun handleInvalidMenuItem(ex: InvalidMenuItemException?): ResponseEntity<String?> {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).build<String?>()
    }

}



