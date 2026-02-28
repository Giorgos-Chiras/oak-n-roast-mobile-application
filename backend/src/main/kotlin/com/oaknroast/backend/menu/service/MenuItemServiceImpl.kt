package com.oaknroast.backend.menu.service

import com.oaknroast.backend.menu.DTO.MenuItemCreateDTO
import com.oaknroast.backend.menu.DTO.MenuItemDTO
import com.oaknroast.backend.menu.validator.MenuItemValidator
import com.oaknroast.backend.menu.exception.MenuItemNotFoundException
import com.oaknroast.backend.menu.mapper.MenuItemMapper
import com.oaknroast.backend.menu.model.MenuItem
import com.oaknroast.backend.menu.repository.MenuItemRepository
import org.springframework.stereotype.Service

@Service
class MenuItemServiceImpl(
    private val menuItemRepository: MenuItemRepository,
    private val menuItemMapper: MenuItemMapper,
    private val menuItemValidator: MenuItemValidator,
) : MenuItemService {

    override fun getMenuItemById(id: Long): MenuItemDTO {
        val menuItemEntity: MenuItem =
            menuItemRepository.findMenuItemById(id)
                .orElseThrow { MenuItemNotFoundException(id) }

        return menuItemMapper.toDTO(menuItemEntity)
    }

    override fun createMenuItem(menuItem: MenuItemCreateDTO): MenuItemDTO {
        menuItemValidator.validateCreateMenuItem(menuItem)

        var menuItemEntity: MenuItem = menuItemMapper.toEntity(menuItem)


        val savedEntity = menuItemRepository.save(menuItemEntity)
        println("Saved menu item: $savedEntity")
        println("ID: $savedEntity.id")
        println("Name: $menuItemEntity.name")

        return menuItemMapper.toDTO(savedEntity)

    }
}


