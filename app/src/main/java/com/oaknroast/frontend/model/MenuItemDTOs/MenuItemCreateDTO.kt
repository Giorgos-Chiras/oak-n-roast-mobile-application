package com.oaknroast.backend.menu.DTO


data class MenuItemCreateDTO (
    var name: String,
    var description: String?,
    var basePrice: Double,
    var category: String,
    var type: String,
    var customization: List<String>,
    var imagePath: String? = null


)