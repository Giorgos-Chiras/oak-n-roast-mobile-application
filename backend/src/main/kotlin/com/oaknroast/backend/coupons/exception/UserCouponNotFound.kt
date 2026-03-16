package com.oaknroast.backend.coupons.exception

class UserCouponNotFound(id: Long) : RuntimeException("User coupon not found: $id") {
}