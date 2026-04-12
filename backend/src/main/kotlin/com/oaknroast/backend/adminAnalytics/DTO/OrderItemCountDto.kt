package com.oaknroast.backend.adminAnalytics.DTO


data class OrderItemCountDTO(
    val item: OrderedItemSanitizedDTO,
    val count: Long
)