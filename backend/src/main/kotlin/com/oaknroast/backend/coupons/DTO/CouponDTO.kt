package com.oaknroast.backend.coupons.DTO

import com.oaknroast.backend.coupons.enums.CouponType
import java.time.LocalDate

class CouponDTO(
    val id: Long,
    val name: String,
    val description: String?,
    val type: CouponType,
    val redemptionDescription: String,
    val valid: Boolean,
    val expiryDate: LocalDate?,

)