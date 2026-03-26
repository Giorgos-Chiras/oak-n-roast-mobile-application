package com.oaknroast.backend.cashback.service

import com.oaknroast.backend.cashback.dto.request.CashbackLookupByPhoneRequest
import com.oaknroast.backend.cashback.dto.request.CashbackLookupByQrRequest
import com.oaknroast.backend.cashback.dto.request.EarnCashbackRequest
import com.oaknroast.backend.cashback.dto.request.RedeemCashbackRequest
import com.oaknroast.backend.cashback.dto.response.CashbackAccountResponse
import com.oaknroast.backend.cashback.dto.response.CashbackLookupResponse
import com.oaknroast.backend.cashback.dto.response.CashbackOperationResponse
import com.oaknroast.backend.cashback.dto.response.CashbackPreviewResponse
import com.oaknroast.backend.cashback.dto.response.CashbackTransactionResponse

interface CashbackService {

    fun getCashbackAccountByUserId(userId: Long): CashbackAccountResponse

    fun lookupCustomerByPhone(request: CashbackLookupByPhoneRequest): CashbackLookupResponse

    fun lookupCustomerByQr(request: CashbackLookupByQrRequest): CashbackLookupResponse

    fun previewRedeem(request: RedeemCashbackRequest): CashbackPreviewResponse

    fun earnCashback(request: EarnCashbackRequest): CashbackOperationResponse

    fun redeemCashback(request: RedeemCashbackRequest): CashbackOperationResponse

    fun getTransactionHistory(userId: Long): List<CashbackTransactionResponse>
}