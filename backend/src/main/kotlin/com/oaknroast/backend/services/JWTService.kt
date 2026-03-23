package com.oaknroast.backend.services

import com.oaknroast.backend.user.model.User

import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.SignatureAlgorithm
import io.jsonwebtoken.security.Keys
import org.springframework.stereotype.Service
import java.util.Date
import javax.crypto.SecretKey

@Service
class JwtService {

    private val secret: String = System.getenv("JWT_SECRET")
        ?: throw IllegalStateException("JWT_SECRET environment variable is missing")

    private val secretKey: SecretKey = Keys.hmacShaKeyFor(secret.toByteArray())

    fun generateToken(user: User): String {
        return Jwts.builder()
            .setSubject(user.id.toString())
            .claim("role", user.role.name)
            .claim("phoneNumber", user.phoneNumber)
            .setIssuedAt(Date())
            .setExpiration(Date(System.currentTimeMillis() + 1000L * 60 * 60 * 24 * 7))
            .signWith(secretKey, SignatureAlgorithm.HS256)
            .compact()
    }

    fun extractAllClaims(token: String): Claims {
        return Jwts.parserBuilder()
            .setSigningKey(secretKey)
            .build()
            .parseClaimsJws(token)
            .body
    }

    fun extractUserId(token: String): Long {
        return extractAllClaims(token).subject.toLong()
    }

    fun extractRole(token: String): String {
        return extractAllClaims(token)["role"] as String
    }

    fun isValid(token: String): Boolean {
        return try {
            extractAllClaims(token)
            true
        } catch (_: Exception) {
            false
        }
    }
}