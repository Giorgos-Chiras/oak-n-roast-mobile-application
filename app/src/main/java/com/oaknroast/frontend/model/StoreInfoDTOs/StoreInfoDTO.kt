package com.oaknroast.frontend.model.StoreInfoDTOs
import java.math.BigDecimal

class StoreInfoDTO(
    val id: Long?,
    val name: String?,
    val address: String?,
    val openingHours: String?,
    var cashbackRate: BigDecimal,
    var isClosed: Boolean
)