package com.oaknroast.frontend.model.NewsFeedDTOs

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.content.MediaType

data class EditNewsPostDTO @OptIn(ExperimentalFoundationApi::class) constructor(
    val title: String?,
    val content: String?,
    val removeUri: Boolean
)