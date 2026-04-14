package com.oaknroast.frontend.model.StoreInfoDTOs
import java.math.BigDecimal

data class StoreInfoUpdateDTO(
    val id: Long?,
    val name: String?,
    val address: String?,
    val openingHours: String?,
    var cashbackRate: BigDecimal?,
    val phoneNumber: String?,
    val emailAddress: String?
)