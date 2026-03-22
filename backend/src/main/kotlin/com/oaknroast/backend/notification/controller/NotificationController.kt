package com.oaknroast.backend.notification.controller


import com.oaknroast.backend.auth.DTO.RegisterDeviceTokenRequest
import com.oaknroast.backend.notification.DTO.RegisterTokenRequest
import com.oaknroast.backend.notification.DTO.UnregisterDeviceTokenRequest
import com.oaknroast.backend.notification.service.DeviceTokenService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

import org.springframework.security.core.Authentication

@RestController
@RequestMapping("/notifications")
class NotificationController(
    private val deviceTokenService: DeviceTokenService
) {

    @PostMapping("/tokens")
    fun registerToken(
        @RequestBody request: RegisterDeviceTokenRequest,
        authentication: Authentication
    ): ResponseEntity<Void> {
        val userId = authentication.name.toLong()
        deviceTokenService.registerToken(userId, request.token)
        return ResponseEntity.ok().build()
    }

    @DeleteMapping("/tokens")
    fun unregisterToken(
        @RequestBody request: UnregisterDeviceTokenRequest
    ): ResponseEntity<Void> {
        deviceTokenService.unregisterToken(request.token)
        return ResponseEntity.noContent().build()
    }
}