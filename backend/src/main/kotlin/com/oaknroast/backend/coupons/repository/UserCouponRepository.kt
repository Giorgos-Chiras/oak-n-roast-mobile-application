package com.oaknroast.backend.coupons.repository

import com.oaknroast.backend.coupons.model.UserCoupon
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface UserCouponRepository : JpaRepository<UserCoupon, Long> {
    fun existsByUserIdAndCouponId(userId: Long, couponId: Long): Boolean
    fun findAllByUserIdAndRedeemed(userId: Long, redeemed: Boolean): List<UserCoupon>
    fun findAllByUserId(userId: Long): List<UserCoupon>
    fun findAllByRedeemed(redeemed: Boolean): List<UserCoupon>
}