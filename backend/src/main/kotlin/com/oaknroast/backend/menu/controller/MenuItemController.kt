package com.oaknroast.backend.menu.controller

import com.oaknroast.backend.menu.DTO.MenuItemDTO
import com.oaknroast.backend.menu.exception.MenuItemNotFoundException
import com.oaknroast.backend.menu.service.MenuItemService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
class MenuItemController(private val menuItemService: MenuItemService) {

    @GetMapping("/menu/items/{id}")
    fun getMenuItem(@PathVariable id: Long): ResponseEntity<MenuItemDTO> {
        return ResponseEntity.ok(menuItemService.getMenuItemById(id))
    }


    @ControllerAdvice
    class TaskExceptionHandler {
        @ExceptionHandler(MenuItemNotFoundException::class)
        fun handleOrderNotFound(ex: MenuItemNotFoundException?): ResponseEntity<String?> {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build<String?>()
        }

    }
}


