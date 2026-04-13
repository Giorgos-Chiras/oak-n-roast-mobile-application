package com.oaknroast.frontend.model.NewsFeedDTOs

data class CreateNewsPostDTO (
    val title: String,
    val content: String?,
    val mediaURI: String?
)