package com.oaknroast.frontend.model.NewsFeedDTOs

import java.time.LocalDate

data class NewsPostDTO (
    val id: Long, // Note: Do not show on screen, use only internally by admin for editing/deletion
    val title: String,
    val content: String?,
    val uri: String?,
    val createdAt: LocalDate, // LocalDate as String
    val lastEditedAt: LocalDate? // LocalDate as String
)