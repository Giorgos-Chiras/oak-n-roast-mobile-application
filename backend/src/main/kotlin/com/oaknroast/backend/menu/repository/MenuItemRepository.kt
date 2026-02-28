package com.oaknroast.backend.menu.repository

import com.oaknroast.backend.menu.DTO.MenuItemDTO
import com.oaknroast.backend.menu.enums.MenuItemCategory
import com.oaknroast.backend.menu.model.DrinkItem
import com.oaknroast.backend.menu.model.MenuItem
import java.util.Optional
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface MenuItemRepository : JpaRepository<MenuItem, Long> {

    fun findMenuItemById(id: Long) : Optional<MenuItem>
    fun findMenuItemsByCategory(category: MenuItemCategory) : List<MenuItem>
    fun save(menuItem: MenuItem): MenuItem
}