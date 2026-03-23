package com.oaknroast.backend.notification.service

import com.oaknroast.backend.notification.repository.DeviceTokenRepository
import com.oaknroast.backend.user.enums.Role
import org.springframework.stereotype.Service

import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingException
import com.google.firebase.messaging.Message
import com.google.firebase.messaging.MessagingErrorCode
import com.google.firebase.messaging.MulticastMessage
import com.google.firebase.messaging.Notification


@Service
class NotificationServiceImpl(
    private val deviceTokenRepository: DeviceTokenRepository
) : NotificationService {

    override fun sendToUser(userId: Long, title: String, body: String, data: Map<String, String>) {
        val tokens = deviceTokenRepository.findAllByUserId(userId)
            .map { it.token }
            .distinct()

        println("sendToUser userId=$userId tokens=$tokens title=$title")

        if (tokens.isEmpty()) {
            println("sendToUser: no tokens found for userId=$userId")
            return
        }

        if (tokens.size == 1) {
            val token = tokens.first()

            val message = Message.builder()
                .setNotification(
                    Notification.builder()
                        .setTitle(title)
                        .setBody(body)
                        .build()
                )
                .putAllData(data)
                .setToken(token)
                .build()

            try {
                val response = FirebaseMessaging.getInstance().send(message)
                println("sendToUser success response=$response")
            } catch (e: FirebaseMessagingException) {
                println("sendToUser failed code=${e.messagingErrorCode} message=${e.message}")
                if (e.messagingErrorCode == MessagingErrorCode.UNREGISTERED) {
                    deviceTokenRepository.deleteByToken(token)
                }
                e.printStackTrace()
            }

            return
        }

        tokens.chunked(500).forEach { tokenBatch ->
            val message = MulticastMessage.builder()
                .setNotification(
                    Notification.builder()
                        .setTitle(title)
                        .setBody(body)
                        .build()
                )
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

    override fun sendToStaff(title: String, body: String, data: Map<String, String>) {
        val staffRoles = listOf(Role.CASHIER, Role.ADMIN)

        val staffTokens = deviceTokenRepository.findAllByUserRoleIn(staffRoles)
            .map { it.token }
            .distinct()

        if (staffTokens.isEmpty()) return

        staffTokens.chunked(500).forEach { tokenBatch ->
            val message = MulticastMessage.builder()
                .setNotification(
                    Notification.builder()
                        .setTitle(title)
                        .setBody(body)
                        .build()
                )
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