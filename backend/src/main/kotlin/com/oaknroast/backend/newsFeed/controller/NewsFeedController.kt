package com.oaknroast.backend.newsFeed.controller

import com.oaknroast.backend.menu.DTO.MenuItemDTO
import com.oaknroast.backend.menu.exception.InvalidCategoryException
import com.oaknroast.backend.menu.exception.InvalidMenuItemException
import com.oaknroast.backend.menu.exception.MenuItemNotFoundException
import com.oaknroast.backend.newsFeed.DTO.NewPostDTO
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.net.URI
import com.oaknroast.backend.newsFeed.DTO.PostDTO
import com.oaknroast.backend.newsFeed.service.NewsPostService
import org.springframework.http.MediaType
import org.springframework.web.multipart.MultipartFile
import com.oaknroast.backend.images.service.FileStorageService
import com.oaknroast.backend.newsFeed.DTO.EditPostDTO

@RestController
class NewsFeedController(
    private val newsPostService: NewsPostService,
    private val fileStorageService: FileStorageService
) {

    @GetMapping("/newsFeed/{id}")
    fun getNewsFeed(@PathVariable id: Long): ResponseEntity<PostDTO> {
        return ResponseEntity.ok(newsPostService.getNewsPost(id))
    }

    @GetMapping("/newsFeed/all")
    fun getAllNews(): ResponseEntity<List<PostDTO>> {
        return ResponseEntity.ok(newsPostService.getNewsPosts())
    }

    @PostMapping("/newsFeed", consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    fun createPost(
        @RequestPart("newsPost") dto: NewPostDTO,
        @RequestPart("file", required = false) media: MultipartFile?
    ): ResponseEntity<PostDTO> {
        var createdPost: PostDTO
        if (media != null) {
            val fileURI = fileStorageService.storeFile(media, "newsFeed")
            createdPost = newsPostService.createNewsPost(dto, fileURI)
        } else { createdPost = newsPostService.createNewsPost(dto) }

        val uri = URI.create("/newsFeed/${createdPost.id}")
        return ResponseEntity.created(uri).body(createdPost)
    }

    @PutMapping("/newsFeed/{id}")
    fun updateMenuItem(
        @PathVariable id: Long,
        @RequestBody dto: EditPostDTO
    ): ResponseEntity<PostDTO> {

        val updatedMenuItem = newsPostService.editNewsPost(id, dto)
        return ResponseEntity.ok(updatedMenuItem)
    }

    @DeleteMapping("/newsFeed/{id}")
    fun deletePost(@PathVariable id: Long): ResponseEntity<Void> {
        newsPostService.deleteNewsPost(id)
        return ResponseEntity.noContent().build()
    }

}


@ControllerAdvice
class TaskExceptionHandler {
    @ExceptionHandler(MenuItemNotFoundException::class)
    fun handleOrderNotFound(ex: MenuItemNotFoundException?): ResponseEntity<String?> {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex?.message)
    }

    @ExceptionHandler(InvalidMenuItemException::class)
    fun handleInvalidMenuItem(ex: InvalidMenuItemException?): ResponseEntity<String?> {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex?.message)

    }

    @ExceptionHandler(InvalidCategoryException::class)
    fun handleInvalidCategory(ex: InvalidCategoryException?): ResponseEntity<String?> {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).build<String?>()

    }

}



