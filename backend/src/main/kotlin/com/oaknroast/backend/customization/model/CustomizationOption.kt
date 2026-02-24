package com.oaknroast.backend.customization.model

import java.math.BigDecimal

data class CustomizationOption(
    val id: Long,
    val name: String,
    val price: BigDecimal,
    //TODO: Change to enum
    val type: String
)
