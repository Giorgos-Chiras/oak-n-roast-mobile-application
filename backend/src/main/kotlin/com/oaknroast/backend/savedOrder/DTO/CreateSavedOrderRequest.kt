package com.oaknroast.backend.savedOrder.DTO

data class CreateSavedOrderRequest(
    val orderId: Long,
    val name: String
)