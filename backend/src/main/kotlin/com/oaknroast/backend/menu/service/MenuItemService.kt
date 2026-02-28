package com.oaknroast.backend.menu.service

import com.oaknroast.backend.menu.DTO.MenuItemCreateDTO
import com.oaknroast.backend.menu.DTO.MenuItemDTO
import com.oaknroast.backend.menu.model.MenuItem

interface MenuItemService {

    fun getMenuItemById(id: Long) : MenuItemDTO
    fun createMenuItem(menuItem: MenuItemCreateDTO) : MenuItemDTO

}