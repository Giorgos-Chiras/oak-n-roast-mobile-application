package com.oaknroast.frontend.model.CouponDTOs.DTO

data class CouponDTO(
    val id: Long,
    val name: String,
    val description: String?,
    val type: String,
    val redemptionDescription: String,
    val valid: Boolean,
    val expiryDate: String?,

)