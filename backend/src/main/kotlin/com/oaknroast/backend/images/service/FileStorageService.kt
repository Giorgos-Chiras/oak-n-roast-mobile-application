package com.oaknroast.backend.images.service

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import java.nio.file.Files
import java.nio.file.Paths
import java.nio.file.StandardCopyOption
import java.util.*

@Service
class FileStorageService {

    @Value("\${upload.path}")
    private lateinit var uploadPath: String

    fun storeFile(file: MultipartFile, subFolder: String): String {
        val fileName = UUID.randomUUID().toString() + "_" + file.originalFilename

        val targetDir = Paths.get(uploadPath, subFolder).toAbsolutePath().normalize()
        if (!Files.exists(targetDir)) Files.createDirectories(targetDir)

        val targetLocation = targetDir.resolve(fileName)
        Files.copy(file.inputStream, targetLocation, StandardCopyOption.REPLACE_EXISTING)

        return "$subFolder/$fileName"
    }
}