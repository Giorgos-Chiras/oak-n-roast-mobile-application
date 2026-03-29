package com.oaknroast.backend.newsFeed.model

import com.oaknroast.backend.menu.enums.MenuItemCategory
import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDate

@Entity
@Table(name = "news_post")

open class NewsPost(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    var title: String?,
    var content: String?,

    var mediaURI: String?, // URI link

    var publishDate : LocalDate,

    var lastEditDate: LocalDate? = null
)
