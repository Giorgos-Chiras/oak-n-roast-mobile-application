package com.oaknroast.frontend.repository

import com.oaknroast.frontend.model.CouponDTOs.CouponLookupByQrRequest
import com.oaknroast.frontend.model.CouponDTOs.CouponLookupResponse
import com.oaknroast.frontend.model.CouponDTOs.DTO.CouponCreateDTO
import com.oaknroast.frontend.model.CouponDTOs.DTO.CouponDTO
import com.oaknroast.frontend.model.CouponDTOs.DTO.CouponUpdateDTO
import com.oaknroast.frontend.model.CouponDTOs.DTO.UserCouponDTO
import com.oaknroast.frontend.remote.apiservices.CouponApiService
import com.oaknroast.frontend.remote.safeApiCall
import com.oaknroast.frontend.remote.safeApiCallUnit


class CouponRepository(
    private val api: CouponApiService
) {

    suspend fun getUserCoupons(
        userId: Long,
        redeemed: Boolean? = null
    ): Result<List<UserCouponDTO>> =
        safeApiCall { api.getUserCoupons(userId, redeemed) }

    suspend fun getUserCouponById(userCouponId: Long): Result<UserCouponDTO> =
        safeApiCall { api.getUserCouponById(userCouponId) }

    suspend fun redeemUserCoupon(userCouponId: Long): Result<UserCouponDTO> =
        safeApiCall { api.redeemUserCoupon(userCouponId) }

    suspend fun getAllCoupons(): Result<List<CouponDTO>> =
        safeApiCall { api.getAllCoupons() }

    suspend fun lookupCouponByQr(
        request: CouponLookupByQrRequest
    ): Result<CouponLookupResponse> =
        safeApiCall { api.lookupCouponByQr(request) }

    suspend fun getCouponQr(userCouponId: Long): Result<ByteArray> {
        return try {
            val response = api.getCouponQr(userCouponId)
            if (response.isSuccessful) {
                val bytes = response.body()?.bytes()
                if (bytes != null && bytes.isNotEmpty()) {
                    Result.success(bytes)
                } else {
                    Result.failure(Exception("Coupon QR response body was empty"))
                }
            } else {
                Result.failure(Exception("Failed to load coupon QR: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createCoupon(dto: CouponCreateDTO): Result<CouponDTO> =
        safeApiCall { api.createCoupon(dto) }

    suspend fun updateCoupon(id: Long, dto: CouponUpdateDTO): Result<CouponDTO> =
        safeApiCall { api.updateCoupon(id, dto) }

    suspend fun deleteCoupon(id: Long): Result<Unit> =
        safeApiCallUnit { api.deleteCoupon(id) }

    suspend fun toggleCouponValidity(id: Long): Result<CouponDTO> =
        safeApiCall { api.toggleCouponValidity(id) }

    suspend fun assignCouponToUser(userId: Long, couponId: Long): Result<UserCouponDTO> =
        safeApiCall { api.assignCouponToUser(userId, couponId) }

    suspend fun getValidCoupons(): Result<List<CouponDTO>> =
        safeApiCall { api.getValidCoupons() }

    suspend fun getCouponById(id: Long): Result<CouponDTO> =
        safeApiCall { api.getCouponById(id) }
}