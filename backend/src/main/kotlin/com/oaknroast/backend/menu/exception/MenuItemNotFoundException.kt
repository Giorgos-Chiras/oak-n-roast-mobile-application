package com.oaknroast.backend.menu.exception

class MenuItemNotFoundException(id: Long?) :
    RuntimeException("Menu Item with ID $id not found") {
}