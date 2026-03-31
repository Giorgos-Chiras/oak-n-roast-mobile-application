package com.oaknroast.frontend.remote.apiservices


import com.oaknroast.frontend.model.CouponDTOs.CouponLookupByQrRequest
import com.oaknroast.frontend.model.CouponDTOs.CouponLookupResponse
import com.oaknroast.frontend.model.CouponDTOs.DTO.CouponDTO
import com.oaknroast.frontend.model.CouponDTOs.DTO.UserCouponDTO
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.*

interface CouponApiService {

    @GET("/coupons/users/{userId}/coupons")
    suspend fun getUserCoupons(
        @Path("userId") userId: Long,
        @Query("redeemed") redeemed: Boolean? = null
    ): Response<List<UserCouponDTO>>

    @GET("/coupons")
    suspend fun getAllCoupons(
    ): Response<List<CouponDTO>>

    @GET("/coupons/{userCouponId}/qr")
    suspend fun getCouponQr(
        @Path("userCouponId") userCouponId: Long
    ): Response<ResponseBody>

    @GET("/coupons/user/{userCouponId}")
    suspend fun getUserCouponById(
        @Path("userCouponId") userCouponId: Long
    ): Response<UserCouponDTO>

    @POST("/coupons/{userCouponId}/redeem")
    suspend fun redeemUserCoupon(
        @Path("userCouponId") userCouponId: Long
    ): Response<UserCouponDTO>

    @POST("/coupons/lookup/qr")
    suspend fun lookupCouponByQr(
        @Body request: CouponLookupByQrRequest
    ): Response<CouponLookupResponse>
}