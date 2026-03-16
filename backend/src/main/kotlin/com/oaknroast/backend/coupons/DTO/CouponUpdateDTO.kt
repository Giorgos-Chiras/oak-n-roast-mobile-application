package com.oaknroast.backend.coupons.DTO

import com.oaknroast.backend.coupons.enums.CouponType
import java.time.LocalDate

class CouponUpdateDTO(

    val name: String?,

    val description: String?,

    val type: String?,

    val redemptionDescription: String?,

    val expiryDate: LocalDate?
)