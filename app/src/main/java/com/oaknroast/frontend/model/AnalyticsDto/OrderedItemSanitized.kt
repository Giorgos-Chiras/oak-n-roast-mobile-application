package com.oaknroast.frontend.model.AnalyticsDto

import com.oaknroast.frontend.model.CustomizationDTOs.CustomizationDTO
import com.oaknroast.frontend.model.MenuItemDTOs.MenuItemDTO


data class OrderedItemSanitizedDTO(
    val menuItem: MenuItemDTO,
    val customizations: List<CustomizationDTO>,
    val quantity: Int
)