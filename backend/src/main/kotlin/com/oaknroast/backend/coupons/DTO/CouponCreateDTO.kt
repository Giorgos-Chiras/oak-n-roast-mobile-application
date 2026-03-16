package com.oaknroast.backend.coupons.DTO


import java.time.LocalDate

class CouponCreateDTO(

    val name: String,

    val description: String?,

    val type: String,

    val redemptionDescription: String,

    val valid: Boolean = true,

    val expiryDate: LocalDate? = null
)