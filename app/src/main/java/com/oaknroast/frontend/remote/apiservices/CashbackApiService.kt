package com.oaknroast.frontend.remote.apiservices


import com.oaknroast.frontend.model.CashbackDTOs.request.CashbackLookupByPhoneRequestDTO
import com.oaknroast.frontend.model.CashbackDTOs.request.CashbackLookupByQrRequest
import com.oaknroast.frontend.model.CashbackDTOs.request.EarnCashbackRequest
import com.oaknroast.frontend.model.CashbackDTOs.request.RedeemCashbackRequest
import com.oaknroast.frontend.model.CashbackDTOs.response.*
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface CashbackApiService {

    @GET("/cashback/account/{userId}")
    suspend fun getCashbackAccount(
        @Path("userId") userId: Long
    ): Response<CashbackAccountResponse>

    @POST("/cashback/lookup/phone")
    suspend fun lookupCustomerByPhone(
        @Body request: CashbackLookupByPhoneRequestDTO
    ): Response<CashbackLookupResponse>

    @POST("/cashback/lookup/qr")
    suspend fun lookupCustomerByQr(
        @Body request: CashbackLookupByQrRequest
    ): Response<CashbackLookupResponse>

    @POST("/cashback/preview")
    suspend fun previewRedeem(
        @Body request: RedeemCashbackRequest
    ): Response<CashbackPreviewResponse>

    @POST("/cashback/earn")
    suspend fun earnCashback(
        @Body request: EarnCashbackRequest
    ): Response<CashbackOperationResponse>

    @POST("/cashback/redeem")
    suspend fun redeemCashback(
        @Body request: RedeemCashbackRequest
    ): Response<CashbackOperationResponse>

    @GET("/cashback/transactions/{userId}")
    suspend fun getCashbackTransactions(
        @Path("userId") userId: Long
    ): Response<List<CashbackTransactionResponse>>

    @GET("/cashback/{userId}/qr")
    suspend fun getCashbackQr(
        @Path("userId") userId: Long
    ): Response<ResponseBody>
}