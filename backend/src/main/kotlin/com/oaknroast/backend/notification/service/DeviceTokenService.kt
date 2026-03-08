package com.oaknroast.backend.notification.service

interface DeviceTokenService {
    fun registerToken(userId: Long, token: String)
    fun unregisterToken(token: String)
}