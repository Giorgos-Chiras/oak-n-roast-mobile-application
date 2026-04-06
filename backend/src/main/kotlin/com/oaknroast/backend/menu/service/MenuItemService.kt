package com.oaknroast.backend.menu.service

import com.oaknroast.backend.menu.DTO.MenuItemCreateDTO
import com.oaknroast.backend.menu.DTO.MenuItemDTO
import com.oaknroast.backend.menu.DTO.MenuItemUpdateDTO
import com.oaknroast.backend.menu.model.MenuItem
import org.springframework.web.multipart.MultipartFile

interface MenuItemService {

    fun getEntityById(id: Long?): MenuItem
    fun getMenuItemById(id: Long?): MenuItemDTO
    fun getAllMenuItems(): List<MenuItemDTO>
    fun getMenuItemByCategory(category: String): List<MenuItemDTO>
    fun getAllActiveMenuItems(): List<MenuItemDTO>
    fun getActiveMenuItemByCategory(category: String): List<MenuItemDTO>
    fun createMenuItem(menuItem: MenuItemCreateDTO, file: MultipartFile?): MenuItemDTO
    fun updateMenuItem(id: Long, menuItem: MenuItemUpdateDTO, file: MultipartFile?): MenuItemDTO
    fun deleteMenuItem(id: Long)
    fun addCustomization(id: Long, category: String): MenuItemDTO
    fun removeCustomization(id: Long, customization: String): MenuItemDTO
    fun changeActiveStatus(id: Long): MenuItemDTO

}