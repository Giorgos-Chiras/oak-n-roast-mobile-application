package com.oaknroast.backend.coupons.model

import com.oaknroast.backend.UserAndAuth.user.model.User
import jakarta.annotation.Generated
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.time.Instant
import java.time.LocalDateTime


@Table(name = "users_coupons")
@Entity
class UserCoupon (
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    var id: Long? = null,

    @ManyToOne
    @JoinColumn(name = "coupon_id")
    var coupon: Coupon,

    @ManyToOne
    @JoinColumn(name = "user_id")
    var user: User,

    var redeemed: Boolean = false,

    var redeemedAt: LocalDateTime? = null,

    )