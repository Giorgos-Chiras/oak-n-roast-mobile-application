package com.oaknroast.backend.storeInfo.DTO
import java.math.BigDecimal

class StoreInfoUpdateDTO(
    val id: Long?,
    val name: String?,
    val address: String?,
    val openingHours: String?,
    var cashbackRate: BigDecimal?,
)