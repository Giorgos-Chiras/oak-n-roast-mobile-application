package com.oaknroast.frontend.model.CouponDTOs.DTO


class CouponCreateDTO(

    val name: String,

    val description: String?,

    val type: String,

    val redemptionDescription: String,

    val valid: Boolean = true,

    val expiryDate: String? = null
)