package com.oaknroast.frontend.model.StoreInfoDTOs
import java.math.BigDecimal

data class StoreInfoDTO(
    val id: Long?,
    val name: String?,
    val address: String?,
    val openingHours: String?,
    var cashbackRate: BigDecimal,
    val phoneNumber: String?,
    val emailAddress: String?,
    var isClosed: Boolean,
    val statusOverride: String?
)