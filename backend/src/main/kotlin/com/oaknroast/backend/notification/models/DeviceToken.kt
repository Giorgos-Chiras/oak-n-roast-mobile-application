package com.oaknroast.backend.notification.models

import com.oaknroast.backend.user.model.User
import jakarta.persistence.*

import java.time.LocalDateTime

@Entity
@Table(name = "device_tokens")
class DeviceToken(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    var user: User,

    @Column(nullable = false, unique = true, length = 512)
    var token: String,

    @Column(name = "created_at", nullable = false)
    var createdAt: LocalDateTime = LocalDateTime.now()
)