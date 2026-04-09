package com.oaknroast.backend.user.repository

import com.oaknroast.backend.user.enums.AccountStatus
import com.oaknroast.backend.user.model.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.time.LocalDateTime
import java.util.*

@Repository
interface UserRepository : JpaRepository<User, Long> {
    fun findByPhoneNumber(phoneNumber: String): Optional<User>
    fun findByEmail(email: String): Optional<User>
    fun existsByPhoneNumber(phoneNumber: String): Boolean
    fun existsByEmail(email: String): Boolean


        fun findAllByStatusAndDisabledAtBefore(
            status: AccountStatus,
            disabledAt: LocalDateTime
        ): List<User>

}