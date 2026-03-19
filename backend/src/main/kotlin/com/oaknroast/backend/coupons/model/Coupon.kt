package com.oaknroast.backend.coupons.model

import com.oaknroast.backend.coupons.enums.CouponType
import com.oaknroast.backend.UserAndAuth.user.model.User
import jakarta.persistence.*
import java.time.LocalDate



@Table(name = "coupons")
@Entity
class Coupon (
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    var id: Long? = null,

    var name: String,

    var description: String? = null,

    @Enumerated(EnumType.STRING)
    var type: CouponType,

    var redemptionDescription: String,
    var valid : Boolean = true,
    var expiryDate: LocalDate? = null,

    )
