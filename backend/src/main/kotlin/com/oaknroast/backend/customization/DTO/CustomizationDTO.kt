package com.oaknroast.backend.customization.DTO

import java.math.BigDecimal

class CustomizationDTO (
    var id: Long?,

    var name: String,

    var price: BigDecimal,

    var type: String,

    var activeStatus: Boolean
)
