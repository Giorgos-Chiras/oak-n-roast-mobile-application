package com.oaknroast.frontend.model.AnalyticsDto


data class OrderItemCountDTO(
    val item: OrderedItemSanitizedDTO,
    val count: Long
)