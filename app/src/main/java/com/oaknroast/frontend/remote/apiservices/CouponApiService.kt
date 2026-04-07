package com.oaknroast.frontend.remote.apiservices

import com.oaknroast.frontend.model.CouponDTOs.CouponLookupByQrRequest
import com.oaknroast.frontend.model.CouponDTOs.CouponLookupResponse
import com.oaknroast.frontend.model.CouponDTOs.DTO.CouponCreateDTO
import com.oaknroast.frontend.model.CouponDTOs.DTO.CouponDTO
import com.oaknroast.frontend.model.CouponDTOs.DTO.CouponUpdateDTO
import com.oaknroast.frontend.model.CouponDTOs.DTO.UserCouponDTO
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.*

interface CouponApiService {

    @GET("coupons")
    suspend fun getAllCoupons(): Response<List<CouponDTO>>

    @GET("coupons/valid")
    suspend fun getValidCoupons(): Response<List<CouponDTO>>

    @GET("coupons/{id}")
    suspend fun getCouponById(
        @Path("id") id: Long
    ): Response<CouponDTO>

    @POST("coupons")
    suspend fun createCoupon(
        @Body dto: CouponCreateDTO
    ): Response<CouponDTO>

    @PUT("coupons/{id}")
    suspend fun updateCoupon(
        @Path("id") id: Long,
        @Body dto: CouponUpdateDTO
    ): Response<CouponDTO>

    @DELETE("coupons/{id}")
    suspend fun deleteCoupon(
        @Path("id") id: Long
    ): Response<Unit>

    @PUT("coupons/{id}/toggle-validity")
    suspend fun toggleCouponValidity(
        @Path("id") id: Long
    ): Response<CouponDTO>

    @POST("coupons/users/{userId}/coupons/{couponId}")
    suspend fun assignCouponToUser(
        @Path("userId") userId: Long,
        @Path("couponId") couponId: Long
    ): Response<UserCouponDTO>

    @GET("coupons/users/{userId}/coupons")
    suspend fun getUserCoupons(
        @Path("userId") userId: Long,
        @Query("redeemed") redeemed: Boolean? = null
    ): Response<List<UserCouponDTO>>

    @POST("coupons/users/{userId}/coupons/{userCouponId}/redeem")
    suspend fun redeemUserCouponForUser(
        @Path("userId") userId: Long,
        @Path("userCouponId") userCouponId: Long
    ): Response<UserCouponDTO>

    @GET("coupons/{userCouponId}/qr")
    suspend fun getCouponQr(
        @Path("userCouponId") userCouponId: Long
    ): Response<ResponseBody>

    @GET("coupons/user/{userCouponId}")
    suspend fun getUserCouponById(
        @Path("userCouponId") userCouponId: Long
    ): Response<UserCouponDTO>

    @POST("coupons/{userCouponId}/redeem")
    suspend fun redeemUserCoupon(
        @Path("userCouponId") userCouponId: Long
    ): Response<UserCouponDTO>

    @POST("coupons/lookup/qr")
    suspend fun lookupCouponByQr(
        @Body request: CouponLookupByQrRequest
    ): Response<CouponLookupResponse>
}