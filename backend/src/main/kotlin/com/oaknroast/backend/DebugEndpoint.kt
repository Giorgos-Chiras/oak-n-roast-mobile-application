package com.oaknroast.backend

import org.springframework.beans.factory.annotation.Value
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import javax.sql.DataSource

@RestController
@RequestMapping("/debug")
class DebugController(
    private val dataSource: DataSource,
    private val jdbcTemplate: JdbcTemplate
) {

    @Value("\${spring.datasource.url}")
    private lateinit var datasourceUrl: String

    @Value("\${spring.datasource.username}")
    private lateinit var datasourceUsername: String

    @Value("\${spring.datasource.password}")
    private lateinit var datasourcePassword: String

    @GetMapping("/db")
    fun debugDatabase(): Map<String, Any> {
        // Mask the password in logs/response
        val maskedUrl = datasourceUrl.replace(Regex("://.*:.*@"), "://****:****@")
        val maskedPassword = "****"

        println("=== DATABASE DEBUG ===")
        println("URL: $maskedUrl")
        println("Username: $datasourceUsername")
        println("Password: $maskedPassword")

        return try {
            // Test connection by running a simple query
            val result = jdbcTemplate.queryForObject("SELECT 1", Int::class.java)
            mapOf(
                "status" to "success",
                "message" to "Database connection OK",
                "url" to maskedUrl,
                "username" to datasourceUsername,
                "queryResult" to result
            )
        } catch (e: Exception) {
            e.printStackTrace()
            mapOf(
                "status" to "error",
                "message" to "Database connection failed: ${e.message}",
                "url" to maskedUrl,
                "username" to datasourceUsername
            )
        }
    }
}