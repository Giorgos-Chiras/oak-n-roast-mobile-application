package com.oaknroast.backend.cashback.controller


import com.oaknroast.backend.cashback.dto.request.CashbackLookupByPhoneRequest
import com.oaknroast.backend.cashback.dto.request.CashbackLookupByQrRequest
import com.oaknroast.backend.cashback.dto.request.EarnCashbackRequest
import com.oaknroast.backend.cashback.dto.request.RedeemCashbackRequest
import com.oaknroast.backend.cashback.dto.response.*
import com.oaknroast.backend.cashback.service.CashbackService
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/cashback")
class CashbackController(
    private val cashbackService: CashbackService
) {

    @GetMapping("/account/{userId}")
    fun getCashbackAccount(
        @PathVariable userId: Long
    ): CashbackAccountResponse {
        return cashbackService.getCashbackAccountByUserId(userId)
    }

    @PostMapping("/lookup/phone")
    fun lookupByPhone(
        @Valid @RequestBody request: CashbackLookupByPhoneRequest
    ): CashbackLookupResponse {
        return cashbackService.lookupCustomerByPhone(request)
    }

    @PostMapping("/lookup/qr")
    fun lookupByQr(
        @Valid @RequestBody request: CashbackLookupByQrRequest
    ): CashbackLookupResponse {
        return cashbackService.lookupCustomerByQr(request)
    }

    @PostMapping("/preview")
    fun previewRedeem(
        @Valid @RequestBody request: RedeemCashbackRequest
    ): CashbackPreviewResponse {
        return cashbackService.previewRedeem(request)
    }

    @PostMapping("/earn")
    fun earnCashback(
        @Valid @RequestBody request: EarnCashbackRequest
    ): CashbackOperationResponse {
        return cashbackService.earnCashback(request)
    }

    @PostMapping("/redeem")
    fun redeemCashback(
        @Valid @RequestBody request: RedeemCashbackRequest
    ): CashbackOperationResponse {
        return cashbackService.redeemCashback(request)
    }

    @GetMapping("/transactions/{userId}")
    fun getTransactions(
        @PathVariable userId: Long
    ): List<CashbackTransactionResponse> {
        return cashbackService.getTransactionHistory(userId)
    }
}