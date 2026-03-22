package com.oaknroast.backend.notification.repository

import com.oaknroast.backend.notification.models.DeviceToken
import com.oaknroast.backend.UserAndAuth.user.model.Role
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface DeviceTokenRepository : JpaRepository<DeviceToken, Long> {
    fun findByUserId(userId: Long): DeviceToken?
    fun existsByUserId(userId: Long): Boolean
    fun findAllByUserRoleIn(roles: Collection<Role>): List<DeviceToken>
    fun deleteByToken(token: String)
}