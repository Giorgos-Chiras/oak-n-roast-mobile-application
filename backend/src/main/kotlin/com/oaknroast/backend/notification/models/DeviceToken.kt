package com.oaknroast.backend.notification.models

import com.oaknroast.backend.UserAndAuth.user.model.User
import jakarta.persistence.*

@Entity
@Table(name = "device_tokens")
class DeviceToken(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    var user: User,

    @Column(unique = true, nullable = false)
    var token: String,

)