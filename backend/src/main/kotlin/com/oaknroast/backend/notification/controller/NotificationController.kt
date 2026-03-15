package com.oaknroast.backend.notification.controller


import com.oaknroast.backend.notification.DTO.RegisterTokenRequest
import com.oaknroast.backend.notification.service.DeviceTokenService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/notifications")
class NotificationController(
    private val deviceTokenService: DeviceTokenService
) {

    //TODO: Replace with authentication
    @PostMapping("/tokens")
    fun registerToken(
        @RequestBody request: RegisterTokenRequest,
        @RequestParam userId: Long
    ): ResponseEntity<Void> {
        deviceTokenService.registerToken(userId, request.token)
        return ResponseEntity.ok().build()
    }

    @DeleteMapping("/tokens")
    fun unregisterToken(
        @RequestParam token: String
    ): ResponseEntity<Void> {
        deviceTokenService.unregisterToken(token)
        return ResponseEntity.noContent().build()
    }
}