package com.oaknroast.backend.newsFeed.DTO

import java.math.BigDecimal
import java.time.LocalDate

class PostDTO (
    val id: Long,
    val title: String?,
    val content: String?,
    val mediaURI: String?, // link to URI
    val publishDate: LocalDate?,
    val lastEditDate: LocalDate?
)