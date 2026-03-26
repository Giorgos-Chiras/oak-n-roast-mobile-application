package com.oaknroast.frontend.repository

import com.oaknroast.frontend.model.CashbackDTOs.request.CashbackLookupByPhoneRequestDTO
import com.oaknroast.frontend.model.CashbackDTOs.request.CashbackLookupByQrRequest
import com.oaknroast.frontend.model.CashbackDTOs.request.EarnCashbackRequest
import com.oaknroast.frontend.model.CashbackDTOs.request.RedeemCashbackRequest
import com.oaknroast.frontend.model.CashbackDTOs.response.*
import com.oaknroast.frontend.remote.apiservices.CashbackApiService
import com.oaknroast.frontend.remote.safeApiCall

class CashbackRepository(
    private val api: CashbackApiService
) {

    suspend fun getCashbackAccount(userId: Long): Result<CashbackAccountResponse> =
        safeApiCall { api.getCashbackAccount(userId) }

    suspend fun getCashbackQr(userId: Long): Result<ByteArray> {
        return try {
            val response = api.getCashbackQr(userId)

            if (response.isSuccessful) {
                val bytes = response.body()?.bytes()
                if (bytes != null && bytes.isNotEmpty()) {
                    Result.success(bytes)
                } else {
                    Result.failure(Exception("QR code response body was empty"))
                }
            } else {
                Result.failure(Exception("Failed to load QR code: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    suspend fun lookupCustomerByPhone(
        request: CashbackLookupByPhoneRequestDTO
    ): Result<CashbackLookupResponse> =
        safeApiCall { api.lookupCustomerByPhone(request) }

    suspend fun lookupCustomerByQr(
        request: CashbackLookupByQrRequest
    ): Result<CashbackLookupResponse> =
        safeApiCall { api.lookupCustomerByQr(request) }

    suspend fun previewRedeem(
        request: RedeemCashbackRequest
    ): Result<CashbackPreviewResponse> =
        safeApiCall { api.previewRedeem(request) }

    suspend fun earnCashback(
        request: EarnCashbackRequest
    ): Result<CashbackOperationResponse> =
        safeApiCall { api.earnCashback(request) }

    suspend fun redeemCashback(
        request: RedeemCashbackRequest
    ): Result<CashbackOperationResponse> =
        safeApiCall { api.redeemCashback(request) }

    suspend fun getCashbackTransactions(userId: Long): Result<List<CashbackTransactionResponse>> =
        safeApiCall { api.getCashbackTransactions(userId) }
}