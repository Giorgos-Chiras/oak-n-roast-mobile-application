package com.oaknroast.backend.UserAndAuth.user.Repository

import com.oaknroast.backend.UserAndAuth.user.model.User
import org.springframework.data.jpa.repository.JpaRepository
import java.util.*

interface UserRepository : JpaRepository<User, Long> {
    fun findByPhoneNumber(phoneNumber: String): Optional<User>
    fun existsByPhoneNumber(phoneNumber: String): Boolean
    fun findByUsername(username: String): Optional<User>
    fun existsByUsername(username: String): Boolean
    fun existsByEmail(email: String): Boolean
}