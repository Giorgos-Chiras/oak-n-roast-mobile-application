package com.oaknroast.frontend.model.CustomizationDTOs


data class CustomizationDTO (
    var id: Long?,

    var name: String,

    var price: Double,

    var type: String,

    var activeStatus: Boolean
)
