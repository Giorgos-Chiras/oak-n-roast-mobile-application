package com.oaknroast.backend.menu.service

import com.oaknroast.backend.customization.enums.CustomizationType
import com.oaknroast.backend.images.service.FileStorageService
import com.oaknroast.backend.menu.DTO.MenuItemCreateDTO
import com.oaknroast.backend.menu.DTO.MenuItemDTO
import com.oaknroast.backend.menu.DTO.MenuItemUpdateDTO
import com.oaknroast.backend.menu.enums.MenuItemCategory
import com.oaknroast.backend.menu.exception.InvalidMenuItemException
import com.oaknroast.backend.menu.exception.MenuItemNotFoundException
import com.oaknroast.backend.menu.mapper.MenuItemMapper
import com.oaknroast.backend.menu.model.DrinkItem
import com.oaknroast.backend.menu.model.MenuItem
import com.oaknroast.backend.menu.repository.MenuItemRepository
import com.oaknroast.backend.menu.validator.MenuItemValidator
import com.oaknroast.backend.order.repository.OrderItemRepository
import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile

@Service
class MenuItemServiceImpl(
    private val menuItemRepository: MenuItemRepository,
    private val menuItemMapper: MenuItemMapper,
    private val menuItemValidator: MenuItemValidator,
    private val fileStorageService: FileStorageService,
    private val orderItemRepository: OrderItemRepository
) : MenuItemService {

    override fun getEntityById(id: Long?): MenuItem {
        if (id == null) throw MenuItemNotFoundException(null)

        val item = menuItemRepository.findMenuItemById(id)
            .orElseThrow { MenuItemNotFoundException(id) }

        println("Fetched item id=${item.id}, runtimeType=${org.hibernate.Hibernate.getClass(item).simpleName}")

        return item
    }

    override fun getMenuItemById(id: Long?): MenuItemDTO {
        val menuItemEntity: MenuItem = getEntityById(id)

        return menuItemMapper.toDTO(menuItemEntity)
    }

    override fun getAllMenuItems(): List<MenuItemDTO> {
        val menuItemsDTO: MutableList<MenuItemDTO> = mutableListOf<MenuItemDTO>()
        val items: List<MenuItem> = menuItemRepository.findAll()

        for (item in items) {
            menuItemsDTO.add(menuItemMapper.toDTO(item))
        }
        return menuItemsDTO
    }

    override fun getMenuItemByCategory(category: String): List<MenuItemDTO> {
        try {
            MenuItemCategory.valueOf(category)
        } catch (ex: IllegalArgumentException) {
            throw InvalidMenuItemException("Invalid category: $category")
        }

        var menuItemsDTO: MutableList<MenuItemDTO> = mutableListOf()
        var items: List<MenuItem> = menuItemRepository.findMenuItemsByCategory(MenuItemCategory.valueOf(category))

        for (item in items) {
            menuItemsDTO.add(menuItemMapper.toDTO(item))
        }
        return menuItemsDTO
    }

    override fun getAllActiveMenuItems(): List<MenuItemDTO> {
        return getAllMenuItems().filter { it.activeStatus }
    }

    override fun getActiveMenuItemByCategory(category: String): List<MenuItemDTO> {
        return getMenuItemByCategory(category).filter { it.activeStatus }
    }


    override fun createMenuItem(menuItem: MenuItemCreateDTO, file: MultipartFile?): MenuItemDTO {

        if (file != null && !file.isEmpty) {
            val savedPath = fileStorageService.storeFile(file, "menu")
            menuItem.imagePath = savedPath
        } else {
            menuItem.imagePath = null
        }
        menuItemValidator.validateCreateMenuItem(menuItem)

        var menuItemEntity: MenuItem = menuItemMapper.toEntity(menuItem)

        val savedEntity = menuItemRepository.save(menuItemEntity)

        return menuItemMapper.toDTO(savedEntity)

    }

    override fun updateMenuItem(
        id: Long,
        menuItem: MenuItemUpdateDTO,
        file: MultipartFile?
    ): MenuItemDTO {

        menuItemValidator.validateMenuUpdateItem(menuItem)

        val existingItem = menuItemRepository.findById(id)
            .orElseThrow { MenuItemNotFoundException(id) }

        existingItem.name = menuItem.name ?: existingItem.name
        existingItem.description = menuItem.description ?: existingItem.description

        existingItem.category = menuItem.category
            ?.let { MenuItemCategory.valueOf(it) } ?: existingItem.category

        existingItem.basePrice = menuItem.basePrice ?: existingItem.basePrice

        if (file != null && !file.isEmpty) {
            val savedPath = fileStorageService.storeFile(file, "menu")
            existingItem.imagePath = savedPath
        } else if (menuItem.imagePath != null) {
            existingItem.imagePath = menuItem.imagePath
        }

        val savedItem = menuItemRepository.save(existingItem)

        return menuItemMapper.toDTO(savedItem)
    }


    @Transactional
    override fun deleteMenuItem(id: Long) {
        val item = menuItemRepository.findById(id)
            .orElseThrow { MenuItemNotFoundException(id) }

        if (orderItemRepository.existsOrderItemByMenuItem(item)) {
            item.activeStatus = false
            menuItemRepository.save(item)
        } else {
            menuItemRepository.delete(item)
        }
    }

    override fun addCustomization(id: Long, customization: String): MenuItemDTO {
        val menuItem = menuItemRepository.findById(id)
            .orElseThrow { MenuItemNotFoundException(id) }


        if (menuItem is DrinkItem) {
            menuItemValidator.validateAddCustomization(menuItem.availableCustomizations, customization)

            menuItem.availableCustomizations.add(CustomizationType.valueOf(customization))
        } else {
            throw InvalidMenuItemException("Menu Item can't have customizations ")
        }

        var updatedMenuItem: MenuItem = menuItemRepository.save(menuItem)
        return menuItemMapper.toDTO(updatedMenuItem)

    }

    override fun removeCustomization(id: Long, customization: String): MenuItemDTO {
        val menuItem = menuItemRepository.findById(id)
            .orElseThrow { MenuItemNotFoundException(id) }


        if (menuItem is DrinkItem) {
            menuItemValidator.validateRemoveCustomization(menuItem.availableCustomizations, customization)

            menuItem.availableCustomizations.remove(CustomizationType.valueOf(customization))
        } else {
            throw InvalidMenuItemException("Menu Item can't have customizations ")
        }

        var updatedMenuItem: MenuItem = menuItemRepository.save(menuItem)
        return menuItemMapper.toDTO(updatedMenuItem)

    }

    override fun changeActiveStatus(id: Long): MenuItemDTO {
        val menuItem = menuItemRepository.findById(id)
            .orElseThrow { MenuItemNotFoundException(id) }

        menuItem.activeStatus = !menuItem.activeStatus
        var savedItem: MenuItem = menuItemRepository.save(menuItem)

        return (menuItemMapper.toDTO(savedItem))
    }
}


