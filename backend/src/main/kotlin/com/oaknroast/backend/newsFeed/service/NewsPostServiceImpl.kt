package com.oaknroast.backend.newsFeed.service

import com.oaknroast.backend.newsFeed.DTO.EditPostDTO
import com.oaknroast.backend.newsFeed.DTO.NewPostDTO
import com.oaknroast.backend.newsFeed.DTO.PostDTO
import com.oaknroast.backend.newsFeed.exception.InvalidNewsPostIdException
import com.oaknroast.backend.newsFeed.exception.NewsPostNotFoundException
import com.oaknroast.backend.newsFeed.mapper.NewsPostMapper
import com.oaknroast.backend.newsFeed.model.NewsPost
import com.oaknroast.backend.newsFeed.repository.NewsPostRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@Service
@Transactional
class NewsPostServiceImpl(
    private val postRepo: NewsPostRepository,
    private val postMapper: NewsPostMapper
) : NewsPostService {

    override fun createNewsPost(dto: NewPostDTO, mediaURI: String?): PostDTO {
        val newNewsPost: NewsPost = postMapper.toEntity(dto, mediaURI)
        val saidPost: NewsPost = postRepo.save(newNewsPost)
        return postMapper.toDTO(saidPost)
    }

    override fun editNewsPost(id: Long, dto: EditPostDTO, uri: String?): PostDTO {
        val postLookupResult = postRepo.findNewsPostById(id)
        if (postLookupResult.isPresent) {
            if(dto.title !== null){
                postRepo.updateNewsPostTitleById(id, dto.title)
            }
            if(dto.content !== null){
                postRepo.updateNewsPostContentById(id, dto.content)
            }
            if(dto.removeUri) postRepo.updateNewsPostMediaURIById(id, null)
            else if (uri !== null){
                postRepo.updateNewsPostMediaURIById(id, uri)
            }

            val lastEditDate: LocalDate = LocalDate.now()
            postRepo.updateNewsPostLastEditDateById(id, lastEditDate)

            // I hate this, its redundant but its also "safer". Future maintainers, optimize this
            val post: NewsPost = postRepo.findNewsPostById(id).get()
            return postMapper.toDTO(post)
        }
        else {
            throw NewsPostNotFoundException(id)
        }
    }

    override fun deleteNewsPost(id: Long){
        if (postRepo.findNewsPostById(id).isPresent) {
            postRepo.deleteNewsPostById(id)
        }
        else {
            throw NewsPostNotFoundException(id)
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


