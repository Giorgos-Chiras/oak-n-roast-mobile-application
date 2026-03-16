package com.oaknroast.backend.coupons.repository

import com.oaknroast.backend.coupons.model.CouponTransaction
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface CouponTransactionRepository : JpaRepository<CouponTransaction, Long> {
    fun findByUserId(userId: Long): List<CouponTransaction>
    fun findByCouponId(couponId: Long): List<CouponTransaction>
}