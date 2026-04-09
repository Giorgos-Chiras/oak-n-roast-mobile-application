package com.oaknroast.frontend.model.NewsFeedDTOs

import androidx.compose.foundation.content.MediaType

data class EditNewsPostDTO (
    val title: String?,
    val content: String?,
    val media: MediaType?
)