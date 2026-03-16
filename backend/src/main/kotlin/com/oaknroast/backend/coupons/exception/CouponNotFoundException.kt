package com.oaknroast.backend.coupons.exception

class CouponNotFoundException(id: Long) : RuntimeException("Coupon with id $id not found") {
}