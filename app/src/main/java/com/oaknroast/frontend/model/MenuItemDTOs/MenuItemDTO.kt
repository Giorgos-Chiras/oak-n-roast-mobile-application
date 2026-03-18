package com.oaknroast.frontend.model.MenuItemDTOs


data class MenuItemDTO(
    var id: Long? = null,
    var name: String?,
    var description: String?,
    var basePrice: Double,
    var category: String,
    var type: String,
    var customization: List<String>,
    var activeStatus: Boolean,
    var imagePath: String? = null

)