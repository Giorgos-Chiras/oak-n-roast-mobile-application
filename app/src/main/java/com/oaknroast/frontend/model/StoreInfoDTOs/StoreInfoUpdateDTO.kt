package com.oaknroast.frontend.model.StoreInfoDTOs
import java.math.BigDecimal

class StoreInfoUpdateDTO(
    val id: Long?,
    val name: String?,
    val address: String?,
    val openingHours: String?,
    var cashbackRate: BigDecimal?,
)