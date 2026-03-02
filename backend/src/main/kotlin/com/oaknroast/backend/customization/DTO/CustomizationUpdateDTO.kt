package com.oaknroast.backend.customization.DTO

import com.oaknroast.backend.customization.enums.CustomizationType
import java.math.BigDecimal

class CustomizationUpdateDTO (
    var name: String?,

    var price: BigDecimal?,

    var type: String?
)
