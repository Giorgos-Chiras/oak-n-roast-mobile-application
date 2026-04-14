package com.oaknroast.backend.storeInfo.DTO
import com.oaknroast.backend.storeInfo.enums.StoreStatusOverride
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
    val statusOverride: StoreStatusOverride
)