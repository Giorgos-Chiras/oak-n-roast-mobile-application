package com.oaknroast.frontend.model.SavedOrderDTOs

data class CreateSavedOrderRequest(
    val orderId: Long,
    val name: String
)