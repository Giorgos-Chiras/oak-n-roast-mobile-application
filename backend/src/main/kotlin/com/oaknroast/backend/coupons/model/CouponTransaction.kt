package com.oaknroast.backend.coupons.model

import jakarta.persistence.*

import com.oaknroast.backend.UserAndAuth.user.model.User
import java.time.LocalDateTime

@Entity
@Table(name = "coupon_transactions")
class CouponTransaction(

        @Id @GeneratedValue(strategy = GenerationType.AUTO)
        var id: Long? = null,

        @ManyToOne
        @JoinColumn(name = "coupon_id", nullable = false)
        var coupon: Coupon,

        @ManyToOne
        @JoinColumn(name = "user_id", nullable = false)
        var user: User,

        @Column(nullable = false)
        var timestamp: LocalDateTime,
)