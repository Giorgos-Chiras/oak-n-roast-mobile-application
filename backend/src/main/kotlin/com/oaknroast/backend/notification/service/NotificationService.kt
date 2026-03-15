package com.oaknroast.backend.notification.service


interface NotificationService {


    fun sendToUser(userId: Long, title: String, body: String, data: Map<String, String> = emptyMap())

    fun sendToStaff(title: String, body: String, data: Map<String, String> = emptyMap())
}