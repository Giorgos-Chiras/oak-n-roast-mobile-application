package com.oaknroast.backend.newsFeed.service

import com.oaknroast.backend.newsFeed.DTO.DeletePostDTO
import com.oaknroast.backend.newsFeed.DTO.EditPostDTO
import com.oaknroast.backend.newsFeed.DTO.NewPostDTO
import com.oaknroast.backend.newsFeed.DTO.PostDTO

interface NewsPostService {

    fun createNewsPost(dto: NewPostDTO): PostDTO
    fun editNewsPost(dto: EditPostDTO): PostDTO
    fun deleteNewsPost(dto: DeletePostDTO)
    fun getNewsPosts(): List<PostDTO>
    fun getNewsPost(id: Long?): PostDTO?
}