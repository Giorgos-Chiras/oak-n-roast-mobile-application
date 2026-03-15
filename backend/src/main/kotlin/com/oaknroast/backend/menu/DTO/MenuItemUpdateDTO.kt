package com.oaknroast.backend.menu.DTO

import java.math.BigDecimal

class MenuItemUpdateDTO (
    var name: String?,
    var description: String?,
    var basePrice: BigDecimal?,
    var category: String?,
    var imagePath: String?
)