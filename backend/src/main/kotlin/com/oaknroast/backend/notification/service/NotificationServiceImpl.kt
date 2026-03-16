package com.oaknroast.backend.notification.service

import com.google.firebase.messaging.*
import com.oaknroast.backend.notification.repository.DeviceTokenRepository
import com.oaknroast.backend.UserAndAuth.user.model.Role
import org.springframework.stereotype.Service


@Service
class NotificationServiceImpl(
    private val deviceTokenRepository: DeviceTokenRepository
) : NotificationService {

    override fun sendToUser(userId: Long, title: String, body: String, data: Map<String, String>) {
        val token = deviceTokenRepository.findByUserId(userId)?.token ?: return

        val message = Message.builder()
            .setNotification(Notification.builder()
                .setTitle(title)
                .setBody(body)
                .build())
            .putAllData(data)
            .setToken(token)
            .build()

        try {
            FirebaseMessaging.getInstance().send(message)
        } catch (e: FirebaseMessagingException) {
            if (e.messagingErrorCode == MessagingErrorCode.UNREGISTERED) {
                deviceTokenRepository.deleteByToken(token)
            }
            e.printStackTrace()
        }
    }

    override fun sendToStaff(title: String, body: String, data: Map<String, String>) {
        val staffRoles = listOf(Role.CASHIER, Role.ADMIN)
        val staffTokens = deviceTokenRepository.findAllByUserRoleIn(staffRoles)
            .map { it.token }
            .distinct()

        if (staffTokens.isEmpty()) return

        staffTokens.chunked(500).forEach { tokenBatch ->
            val message = MulticastMessage.builder()
                .setNotification(Notification.builder()
                    .setTitle(title)
                    .setBody(body)
                    .build())
                .putAllData(data)
                .addAllTokens(tokenBatch)
                .build()

            try {
                val response = FirebaseMessaging.getInstance().sendEachForMulticast(message)
                response.responses.forEachIndexed { index, resp ->
                    if (!resp.isSuccessful) {
                        deviceTokenRepository.deleteByToken(tokenBatch[index])
                    }
                }
            } catch (e: FirebaseMessagingException) {
                e.printStackTrace()
            }
        }
    }
}