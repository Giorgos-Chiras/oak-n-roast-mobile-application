package com.oaknroast.frontend.utils

import com.oaknroast.frontend.model.CouponDTOs.DTO.CouponDTO
import com.oaknroast.frontend.model.CouponDTOs.DTO.UserCouponDTO
import java.time.LocalDate
import java.time.format.DateTimeFormatter

fun isCouponExpired(date: String?): Boolean {
    return try {
        date?.let { LocalDate.parse(it).isBefore(LocalDate.now()) } ?: false
    } catch (e: Exception) {
        false
    }
}

fun getCouponStatus(
    userCoupon: UserCouponDTO,
    coupon: CouponDTO?
): String {
    val isExpired = isCouponExpired(coupon?.expiryDate)

    return when {
        userCoupon.redeemed -> "Redeemed"
        coupon?.valid == false -> "Unavailable"
        isExpired -> "Expired"
        else -> "Available"
    }
}

fun getCouponPriority(
    userCoupon: UserCouponDTO,
    coupon: CouponDTO?
): Int {
    val status = getCouponStatus(userCoupon, coupon)

    return when (status) {
        "Available" -> 0
        "Expired" -> 1
        "Redeemed" -> 2
        else -> 3
    }
}

fun formatCouponExpiryDate(date: String?): String {
    return try {
        if (date == null) return "No expiration"
        val parsed = LocalDate.parse(date)
        parsed.format(DateTimeFormatter.ofPattern("dd MMM yyyy"))
    } catch (e: Exception) {
        date ?: "No expiration"
    }
}
