package com.oaknroast.backend.adminAnalytics.DTO

import com.oaknroast.backend.customization.DTO.CustomizationDTO
import com.oaknroast.backend.customization.model.Customization
import com.oaknroast.backend.menu.DTO.MenuItemDTO
import com.oaknroast.backend.menu.model.MenuItem

// The sole usage of this class is in case the shallow checks arent enough


data class OrderedItemSanitized(
    val menuItem: MenuItem,
    val customizations: List<Customization>,
    val quantity: Int
)

data class OrderedItemSanitizedDTO(
    val menuItem: MenuItemDTO,
    val customizations: List<CustomizationDTO>,
    val quantity: Int
)