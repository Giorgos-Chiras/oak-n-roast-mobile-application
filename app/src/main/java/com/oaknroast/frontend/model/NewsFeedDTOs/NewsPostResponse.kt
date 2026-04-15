package com.oaknroast.frontend.model.NewsFeedDTOs

data class NewsPostResponse (
    val id: Long, // Note: Do not show on screen, use only internally by admin for editing/deletion
    val title: String,
    val content: String?,
    val mediaURI: String?,
    val publishDate: String, // LocalDate as String
    val lastEditDate: String? // LocalDate as String
)
