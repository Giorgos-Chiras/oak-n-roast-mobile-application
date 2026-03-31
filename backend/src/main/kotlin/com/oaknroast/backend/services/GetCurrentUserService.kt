package com.oaknroast.backend.services

import com.oaknroast.backend.user.model.User
import com.oaknroast.backend.user.repository.UserRepository
import org.springframework.http.HttpStatus
import org.springframework.security.core.Authentication
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException
@Service
class CurrentUserService(
    private val userRepository: UserRepository
) {

    fun getCurrentUserId(): Long {
        val authentication = SecurityContextHolder.getContext().authentication
            ?: throw IllegalStateException("No authentication found")

        if (!authentication.isAuthenticated || authentication.name == "anonymousUser") {
            throw IllegalStateException("User is not authenticated")
        }

        return authentication.name.toLongOrNull()
            ?: throw IllegalStateException("Invalid authenticated user id: ${authentication.name}")
    }

    fun getCurrentUser(): User {
        val userId = getCurrentUserId()

        return userRepository.findById(userId)
            .orElseThrow {
                IllegalStateException("Authenticated user not found for id: $userId")
            }
    }

    fun hasRole(role: String): Boolean {
        val authentication: Authentication = SecurityContextHolder.getContext().authentication
            ?: return false

        return authentication.authorities.any { it.authority == "ROLE_$role" }
    }

    fun verifyCustomerOwnershipOrThrow(resourceUserId: Long) {

        if (hasRole("CUSTOMER")) {

            val currentUserId = getCurrentUserId()

            if (currentUserId != resourceUserId) {
                throw ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can only access your own resources"
                )
            }
        }
    }
}