package com.oaknroast.backend.user.repository

import com.oaknroast.backend.user.model.Role
import com.oaknroast.backend.user.model.User
import org.springframework.data.jpa.repository.JpaRepository
import java.util.*

interface UserRepository : JpaRepository<User, Long> {

    fun findByPhoneNumber(phoneNumber: String): Optional<User>

    fun existsByPhoneNumber(phoneNumber: String): Boolean

}