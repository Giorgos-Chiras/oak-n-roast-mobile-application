package com.oaknroast.backend.services

import org.springframework.security.core.Authentication
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Service

@Service
class CurrentUserService {

    fun getCurrentUserId(): Long {
        val authentication = SecurityContextHolder.getContext().authentication
            ?: throw IllegalStateException("No authentication found")

        if (!authentication.isAuthenticated || authentication.name == "anonymousUser") {
            throw IllegalStateException("User is not authenticated")
        }

        return authentication.name.toLong()
    }


    fun hasRole(role: String): Boolean {
        val authentication: Authentication = SecurityContextHolder.getContext().authentication
            ?: return false

        return authentication.authorities.any { it.authority == "ROLE_$role" }
    }
}