 package com.oaknroast.backend.configs

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Configuration
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Paths
import kotlin.io.path.exists

@Configuration
class WebConfig : WebMvcConfigurer {

    @Value("\${upload.path}")
    private lateinit var uploadPath: String

    override fun addResourceHandlers(registry: ResourceHandlerRegistry) {
        val rootPath = Paths.get(uploadPath).toAbsolutePath().normalize()

        val absolutePath = rootPath.toUri().toString()

        try {
            if (!rootPath.exists()) {
                Files.createDirectories(rootPath)
            }
        } catch (e: IOException) {
            println("Error creating directory: \${e.message}")
        }

        registry.addResourceHandler("/images/**")
            .addResourceLocations(absolutePath)
            .addResourceLocations("classpath:/static/")
    }
}