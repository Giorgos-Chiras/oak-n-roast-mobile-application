package com.oaknroast.backend.newsFeed.repository

import com.oaknroast.backend.newsFeed.model.NewsPost
import org.springframework.transaction.annotation.Transactional
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.util.*

@Repository
interface NewsPostRepository : JpaRepository<NewsPost, Long> {

    fun findNewsPostById(id: Long): Optional<NewsPost>
    @Transactional
    @Modifying(clearAutomatically = true)
    @Query("UPDATE NewsPost n SET n.title = :title WHERE n.id = :id")
    fun updateNewsPostTitleById(
        @Param("id") id: Long,
        @Param("title") newsPostTitle: String
    ): Int


    @Transactional
    @Modifying(clearAutomatically = true)
    @Query("UPDATE NewsPost n SET n.content = :content WHERE n.id = :id")
    fun updateNewsPostContentById(
        @Param("id") id: Long,
        @Param("content") newsPostContent: String
    ): Int


    @Transactional
    @Modifying(clearAutomatically = true)
    @Query("UPDATE NewsPost n SET n.mediaURI = :mediaURI WHERE n.id = :id")
    fun updateNewsPostMediaURIById(
        @Param("id") id: Long,
        @Param("mediaURI") newsPostMediaURI: String?
    ): Int
    @Transactional
    @Modifying(clearAutomatically = true)
    @Query("UPDATE NewsPost n SET n.lastEditDate = :lastEditDate WHERE n.id = :id")
    fun updateNewsPostLastEditDateById(
        @Param("id") id: Long,
        @Param("lastEditDate") lastEditDate: LocalDate
    ): Int
    @Transactional
    fun deleteNewsPostById(id: Long)   // Maybe as ": Result<Unit>"?

}