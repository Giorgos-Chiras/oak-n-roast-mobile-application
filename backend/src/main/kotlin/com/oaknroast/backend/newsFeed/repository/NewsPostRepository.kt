package com.oaknroast.backend.newsFeed.repository

import com.oaknroast.backend.menu.DTO.MenuItemDTO
import com.oaknroast.backend.menu.enums.MenuItemCategory
import com.oaknroast.backend.menu.model.MenuItem
import com.oaknroast.backend.newsFeed.model.NewsPost
import java.util.Optional
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
interface NewsPostRepository : JpaRepository<NewsPost, Long> {

    fun findNewsPostById(id: Long): Optional<NewsPost>
    fun createNewsPost()
    fun updateNewsPostTitleById(id: Long, newsPostTitle: String)
    fun updateNewsPostContentById(id: Long, newsPostContent: String)
    fun updateNewsPostMediaURIById(id: Long, newsPostMediaURI: String)
    fun updateNewsPostLastEditDateById(id: Long, lastEditDate: LocalDate)
    fun deleteNewsPostById(id: Long)   // Maybe as ": Result<Unit>"?
}