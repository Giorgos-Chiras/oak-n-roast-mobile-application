package com.oaknroast.backend.storeInfo.DTO
import java.math.BigDecimal

class StoreInfoDTO(
    val id: Long?,
    val name: String?,
    val address: String?,
    val openingHours: String?,
    var cashbackRate: BigDecimal,
    var isClosed: Boolean
)