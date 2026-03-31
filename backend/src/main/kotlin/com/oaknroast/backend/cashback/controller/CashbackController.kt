package com.oaknroast.backend.cashback.controller


import com.oaknroast.backend.cashback.dto.request.CashbackLookupByPhoneRequest
import com.oaknroast.backend.cashback.dto.request.CashbackLookupByQrRequest
import com.oaknroast.backend.cashback.dto.request.EarnCashbackRequest
import com.oaknroast.backend.cashback.dto.request.RedeemCashbackRequest
import com.oaknroast.backend.cashback.dto.response.*
import com.oaknroast.backend.cashback.service.CashbackService
import com.oaknroast.backend.services.QrCodeService
import jakarta.validation.Valid
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/cashback")
class CashbackController(
    private val cashbackService: CashbackService,
    private val qrCodeService: QrCodeService,
) {

    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    @GetMapping("/account/{userId}")
    fun getCashbackAccount(
        @PathVariable userId: Long
    ): CashbackAccountResponse {
        return cashbackService.getCashbackAccountByUserId(userId)
    }

    @PreAuthorize("hasAnyRole('CASHIER', 'ADMIN')")
    @PostMapping("/lookup/phone")
    fun lookupByPhone(
        @Valid @RequestBody request: CashbackLookupByPhoneRequest
    ): CashbackLookupResponse {
        return cashbackService.lookupCustomerByPhone(request)
    }

    @PreAuthorize("hasAnyRole('CASHIER', 'ADMIN')")
    @PostMapping("/lookup/qr")
    fun lookupByQr(
        @Valid @RequestBody request: CashbackLookupByQrRequest
    ): CashbackLookupResponse {
        return cashbackService.lookupCustomerByQr(request)
    }

    @PreAuthorize("hasAnyRole('CASHIER', 'ADMIN')")
    @PostMapping("/preview")
    fun previewRedeem(
        @Valid @RequestBody request: RedeemCashbackRequest
    ): CashbackPreviewResponse {
        return cashbackService.previewRedeem(request)
    }

    @PreAuthorize("hasAnyRole('CASHIER', 'ADMIN')")
    @PostMapping("/earn")
    fun earnCashback(
        @Valid @RequestBody request: EarnCashbackRequest
    ): CashbackOperationResponse {
        return cashbackService.earnCashback(request)
    }

    @PreAuthorize("hasAnyRole('CASHIER', 'ADMIN')")
    @PostMapping("/redeem")
    fun redeemCashback(
        @Valid @RequestBody request: RedeemCashbackRequest
    ): CashbackOperationResponse {
        return cashbackService.redeemCashback(request)
    }

    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    @GetMapping("/transactions/{userId}")
    fun getTransactions(
        @PathVariable userId: Long
    ): List<CashbackTransactionResponse> {
        return cashbackService.getTransactionHistory(userId)
    }

    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    @GetMapping("/{userId}/qr", produces = [MediaType.IMAGE_PNG_VALUE])
    fun generateCashbackQr(
        @PathVariable userId: Long
    ): ResponseEntity<ByteArray> {
        val account = cashbackService.getCashbackAccountByUserId(userId)

        val qrContent = """{"type":"cashback","accountId":${account.accountId}}"""
        val qrBytes = qrCodeService.generateQrCode(qrContent)

        return ResponseEntity
            .ok()
            .contentType(MediaType.IMAGE_PNG)
            .body(qrBytes)
    }
}