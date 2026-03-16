package com.oaknroast.backend.coupons.repository

import com.oaknroast.backend.coupons.model.Coupon
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface CouponRepository : JpaRepository<Coupon, Long> {

    fun findCouponById(id: Long): Coupon?
    fun findAllByValidTrue() : List<Coupon>
}