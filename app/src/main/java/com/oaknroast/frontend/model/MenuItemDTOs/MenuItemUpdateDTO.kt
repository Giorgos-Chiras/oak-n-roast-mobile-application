package com.oaknroast.frontend.model.MenuItemDTOs


data class MenuItemUpdateDTO (
    var name: String?,
    var description: String?,
    var basePrice: Double?,
    var category: String?,
    var imagePath: String?,
)