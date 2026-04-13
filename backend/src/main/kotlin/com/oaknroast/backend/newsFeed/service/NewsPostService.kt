package com.oaknroast.backend.newsFeed.service

import com.oaknroast.backend.newsFeed.DTO.EditPostDTO
import com.oaknroast.backend.newsFeed.DTO.NewPostDTO
import com.oaknroast.backend.newsFeed.DTO.PostDTO

interface NewsPostService {

    fun createNewsPost(dto: NewPostDTO, mediaURI: String? = null): PostDTO
    fun editNewsPost(id: Long, dto: EditPostDTO, uri: String? = null): PostDTO
    fun deleteNewsPost(id: Long)
    fun getNewsPosts(): List<PostDTO>
    fun getNewsPost(id: Long?): PostDTO?
}