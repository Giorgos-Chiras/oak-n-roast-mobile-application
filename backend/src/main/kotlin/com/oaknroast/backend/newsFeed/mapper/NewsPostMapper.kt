package com.oaknroast.backend.newsFeed.mapper

import com.oaknroast.backend.customization.enums.CustomizationType
import com.oaknroast.backend.menu.DTO.MenuItemCreateDTO
import com.oaknroast.backend.menu.DTO.MenuItemDTO
import com.oaknroast.backend.menu.enums.MenuItemCategory
import com.oaknroast.backend.menu.model.DrinkItem
import com.oaknroast.backend.menu.model.MenuItem
import com.oaknroast.backend.newsFeed.DTO.NewPostDTO
import com.oaknroast.backend.newsFeed.DTO.PostDTO
import com.oaknroast.backend.newsFeed.model.NewsPost
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.time.LocalDate

@Service
class NewsPostMapper {

    fun toDTO(newsPost: NewsPost): PostDTO {
        val id: Long = newsPost.id!!
        val title: String? = newsPost.title
        val content: String? = newsPost.content
        val mediaURI: String? = newsPost.mediaURI
        val publishDate: LocalDate = newsPost.publishDate
        val lastEditDate: LocalDate? = newsPost.lastEditDate


        return PostDTO(
            id = id,
            title = title,
            content = content,
            mediaURI = mediaURI,
            publishDate = publishDate,
            lastEditDate = lastEditDate
        )
    }

    fun toEntity(newsPost: NewPostDTO, mediaURI: String? = null): NewsPost {
        val id: Long? = null
        val title: String? = newsPost.title
        val content: String? = newsPost.content
        val mediaURI: String? = mediaURI
        val publishDate: LocalDate = LocalDate.now()
        val lastEditDate: LocalDate? = null

        return NewsPost(
            id,
            title,
            content,
            mediaURI,
            publishDate,
            lastEditDate
        )
    }


}
