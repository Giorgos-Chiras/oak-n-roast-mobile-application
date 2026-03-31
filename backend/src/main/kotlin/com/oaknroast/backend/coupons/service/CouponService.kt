package com.oaknroast.backend.coupons.service

import  com.oaknroast.backend.coupons.DTO.CouponCreateDTO
import com.oaknroast.backend.coupons.DTO.CouponDTO
import com.oaknroast.backend.coupons.DTO.CouponLookupByQrRequest
import com.oaknroast.backend.coupons.DTO.CouponLookupResponse
import com.oaknroast.backend.coupons.DTO.CouponUpdateDTO
import com.oaknroast.backend.coupons.DTO.UserCouponDTO

interface CouponService {

    fun getCouponById(id: Long): CouponDTO

    fun getAllCoupons(): List<CouponDTO>

    fun createCoupon(dto: CouponCreateDTO): CouponDTO

    fun updateCoupon(id: Long, dto: CouponUpdateDTO): CouponDTO

    fun deleteCoupon(id: Long)

    fun toggleCouponValidity(id: Long): CouponDTO

    fun getValidCoupons(): List<CouponDTO>

    fun assignCouponToUser(userId: Long, couponId: Long): UserCouponDTO

    fun getUserCoupons(userId: Long, redeemed: Boolean?): List<UserCouponDTO>;

    fun redeemUserCoupon(userId: Long, userCouponId: Long): UserCouponDTO

    fun getUserCouponById(userCouponId: Long): UserCouponDTO

    fun lookupCouponByQr(request: CouponLookupByQrRequest): CouponLookupResponse
}
