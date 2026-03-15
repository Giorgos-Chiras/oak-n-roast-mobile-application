package com.oaknroast.backend.images.controller

import com.oaknroast.backend.images.service.FileStorageService
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile

@RestController
@RequestMapping("/images")
class ImageController(private val fileStorageService: FileStorageService) {


    @PostMapping("/upload/{folder}")
    fun uploadImage(
        @PathVariable folder: String,
        @RequestParam("file") file: MultipartFile
    ): String {
        val relativePath = fileStorageService.storeFile(file, folder)

        return relativePath
    }

}