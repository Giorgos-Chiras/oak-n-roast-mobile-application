package com.oaknroast.backend.newsFeed.service

import com.oaknroast.backend.newsFeed.DTO.DeletePostDTO
import com.oaknroast.backend.newsFeed.DTO.EditPostDTO
import com.oaknroast.backend.newsFeed.DTO.NewPostDTO
import com.oaknroast.backend.newsFeed.DTO.PostDTO
import com.oaknroast.backend.newsFeed.exception.InvalidNewsPostIdException
import com.oaknroast.backend.newsFeed.exception.NewsPostNotFoundException
import com.oaknroast.backend.newsFeed.mapper.NewsPostMapper
import com.oaknroast.backend.newsFeed.model.NewsPost
import com.oaknroast.backend.newsFeed.repository.NewsPostRepository
import org.springframework.stereotype.Service
import java.time.LocalDate

@Service
class NewsPostServiceImpl(
    private val postRepo: NewsPostRepository,
    private val postMapper: NewsPostMapper
) : NewsPostService {

    override fun createNewsPost(dto: NewPostDTO): PostDTO {
        val newNewsPost: NewsPost = postMapper.toEntity(dto)
        val saidPost: NewsPost = postRepo.save(newNewsPost)
        return postMapper.toDTO(saidPost)
    }

    override fun editNewsPost(dto: EditPostDTO): PostDTO {

        if (postRepo.findNewsPostById(dto.id).isPresent) {
            if(dto.title !== null){
                postRepo.updateNewsPostTitleById(dto.id, dto.title)
            }
            if(dto.content !== null){
                postRepo.updateNewsPostContentById(dto.id, dto.content)
            }
            if(dto.mediaURI !== null){
                postRepo.updateNewsPostMediaURIById(dto.id, dto.mediaURI)
            }

            val lastEditDate: LocalDate = LocalDate.now()
            postRepo.updateNewsPostLastEditDateById(dto.id, lastEditDate)

            // I hate this, its redundant but its also "safer". Future maintainers, optimize this
            val post: NewsPost = postRepo.findNewsPostById(dto.id).get()
            return postMapper.toDTO(post)
        }
        else {
            throw NewsPostNotFoundException(dto.id)
        }
    }

    override fun deleteNewsPost(dto: DeletePostDTO){
        if (postRepo.findNewsPostById(dto.postId).isPresent) {
            postRepo.deleteNewsPostById(dto.postId)
        }
        else {
            throw NewsPostNotFoundException(dto.postId)
        }
    }

    override fun getNewsPosts(): List<PostDTO> {
        // Line suggested by IntelliJ, if something breaks check this
        return postRepo.findAll().map { postMapper.toDTO(it) }
    }

    override fun getNewsPost(id: Long?): PostDTO? {
        if (id == null) throw InvalidNewsPostIdException(null)

        val post = postRepo.findNewsPostById(id)
        if (post.isPresent) return postMapper.toDTO(post.get()) else return null
    }
}


