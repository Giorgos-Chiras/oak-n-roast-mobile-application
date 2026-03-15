package com.oaknroast.backend.menu.DTO

import java.math.BigDecimal

class MenuItemCreateDTO (
    var name: String,
    var description: String?,
    var basePrice: BigDecimal,
    var category: String,
    var type: String,
    var customization: List<String>,
    var imagePath: String? = null


)