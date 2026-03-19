package com.oaknroast.backend.coupons.mapper

import com.oaknroast.backend.coupons.DTO.UserCouponDTO
import com.oaknroast.backend.coupons.model.Coupon
import com.oaknroast.backend.coupons.model.UserCoupon
import com.oaknroast.backend.UserAndAuth.user.model.User
import org.springframework.stereotype.Service

@Service
class UserCouponMapper {

    fun toDTO(userCoupon: UserCoupon): UserCouponDTO {
        return UserCouponDTO(
            id = userCoupon.id!!,
            couponId = userCoupon.coupon.id!!,
            couponName = userCoupon.coupon.name,
            userId = userCoupon.user.id!!,
            userName = userCoupon.user.username,
            redeemed = userCoupon.redeemed,
            redeemedAt = userCoupon.redeemedAt
        )
    }

    fun toEntity(coupon: Coupon, user: User): UserCoupon {
        return UserCoupon(
            id = null,
            coupon = coupon,
            user = user,
            redeemed = false,
            redeemedAt = null
        )
    }
}