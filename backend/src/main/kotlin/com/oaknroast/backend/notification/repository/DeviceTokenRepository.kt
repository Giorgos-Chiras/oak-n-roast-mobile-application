package com.oaknroast.backend.notification.repository

import com.oaknroast.backend.notification.models.DeviceToken
import com.oaknroast.backend.user.enums.Role
import org.springframework.data.jpa.repository.JpaRepository

interface DeviceTokenRepository : JpaRepository<DeviceToken, Long> {
    fun findByToken(token: String): DeviceToken?
    fun findAllByUserId(userId: Long): List<DeviceToken>
    fun findAllByUserRoleIn(roles: List<Role>): List<DeviceToken>
    fun deleteByToken(token: String)
}