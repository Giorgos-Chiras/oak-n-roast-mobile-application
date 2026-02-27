package com.oaknroast.backend.menu.service

import com.oaknroast.backend.menu.DTO.MenuItemDTO

interface MenuItemService {

    fun getMenuItemById(id: Long) : MenuItemDTO
}