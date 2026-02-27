package com.oaknroast.backend.menu.service

import com.oaknroast.backend.menu.DTO.MenuItemDTO
import com.oaknroast.backend.menu.exception.MenuItemNotFoundException
import com.oaknroast.backend.menu.mapper.MenuItemMapper
import com.oaknroast.backend.menu.model.DrinkItem
import com.oaknroast.backend.menu.model.MenuItem
import com.oaknroast.backend.menu.repository.MenuItemRepository
import com.oaknroast.backend.order.exception.OrderNotFoundException
import org.springframework.stereotype.Service
import java.util.Optional

@Service
class MenuItemServiceImpl(
    private val menuItemRepository: MenuItemRepository,
    private val menuItemMapper: MenuItemMapper
) : MenuItemService {

    override fun getMenuItemById(id: Long): MenuItemDTO {
        val menuItemEntity: MenuItem =
            menuItemRepository.findMenuItemById(id)
                .orElseThrow{OrderNotFoundException("Order with ID $id not found") }

        return menuItemMapper.toDTO(menuItemEntity)
    }
}


