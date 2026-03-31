package com.oaknroast.backend.cashback.service

import com.fasterxml.jackson.databind.ObjectMapper
import com.oaknroast.backend.cashback.dto.request.*
import com.oaknroast.backend.cashback.dto.response.*
import com.oaknroast.backend.cashback.enums.CashbackTransactionType
import com.oaknroast.backend.cashback.exception.CashbackOperationException
import com.oaknroast.backend.cashback.exception.CashbackValidationException
import com.oaknroast.backend.cashback.mapper.CashbackMapper
import com.oaknroast.backend.cashback.model.CashbackTransaction
import com.oaknroast.backend.cashback.repository.CashbackAccountRepository
import com.oaknroast.backend.cashback.repository.CashbackTransactionRepository
import com.oaknroast.backend.cashback.validator.CashbackValidator
import com.oaknroast.backend.storeInfo.service.StoreInfoService
import com.oaknroast.backend.user.repository.UserRepository
import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.jvm.optionals.getOrElse

@Service
class CashbackServiceImpl(
    private val cashbackAccountRepository: CashbackAccountRepository,
    private val cashbackTransactionRepository: CashbackTransactionRepository,
    private val userRepository: UserRepository,
    private val storeInfoService: StoreInfoService,
    private val cashbackMapper: CashbackMapper,
    private val cashbackValidator: CashbackValidator,
    private val objectMapper: ObjectMapper
) : CashbackService {

    override fun getCashbackAccountByUserId(userId: Long): CashbackAccountResponse {
        val account = cashbackValidator.validateAccountExists(
            userId,
            cashbackAccountRepository.findByUserId(userId)
        )

        return cashbackMapper.toAccountResponse(account)
    }

    override fun lookupCustomerByPhone(request: CashbackLookupByPhoneRequest): CashbackLookupResponse {
        val normalizedPhoneNumber = request.phoneNumber.trim()

        val user = userRepository.findByPhoneNumber(normalizedPhoneNumber).getOrElse {
            throw CashbackValidationException("No user found for phone number: $normalizedPhoneNumber")

        }

        val account = cashbackValidator.validateAccountExists(
            user.id ?: throw CashbackOperationException("User ID is missing"),
            cashbackAccountRepository.findByUserId(
                user.id ?: throw CashbackOperationException("User ID is missing")
            )
        )

        return cashbackMapper.toLookupResponse(account)
    }

    override fun lookupCustomerByQr(request: CashbackLookupByQrRequest): CashbackLookupResponse {
        val resolvedUserId = resolveUserIdFromQr(request.qrCodeData)

        val account = cashbackValidator.validateAccountExists(
            resolvedUserId,
            cashbackAccountRepository.findByUserId(resolvedUserId)
        )

        return cashbackMapper.toLookupResponse(account)
    }

    override fun previewRedeem(request: RedeemCashbackRequest): CashbackPreviewResponse {
        val customerUserId = request.customerUserId
            ?: throw CashbackValidationException("Customer user ID is required")

        val orderTotal = cashbackValidator.validatePositiveAmount(
            request.orderTotal,
            "Order total"
        )

        val account = cashbackValidator.validateAccountExists(
            customerUserId,
            cashbackAccountRepository.findByUserId(customerUserId)
        )

        cashbackValidator.validateRequestedRedeemAmount(request, account.balance)

        val redeemableAmount = cashbackValidator.calculateRedeemableAmount(
            orderTotal = orderTotal,
            availableBalance = account.balance,
            requestedAmount = request.requestedAmount
        )

        return cashbackMapper.toPreviewResponse(
            userId = customerUserId,
            availableBalance = account.balance,
            redeemableAmount = redeemableAmount
        )
    }

    @Transactional
    override fun earnCashback(request: EarnCashbackRequest): CashbackOperationResponse {
        val customerUserId = request.customerUserId
            ?: throw CashbackValidationException("Customer user ID is required")

        val cashierUserId = request.cashierUserId
            ?: throw CashbackValidationException("Cashier user ID is required")

        val orderTotal = cashbackValidator.validatePositiveAmount(
            request.orderTotal,
            "Order total"
        )

        val lookupMethod = request.lookupMethod
            ?: throw CashbackValidationException("Lookup method is required")

        val customer = userRepository.findById(customerUserId).orElseThrow {
            CashbackValidationException("Customer not found for user ID: $customerUserId")
        }

        val cashier = userRepository.findById(cashierUserId).orElseThrow {
            CashbackValidationException("Cashier not found for user ID: $cashierUserId")
        }

        val account = cashbackValidator.validateAccountExists(
            customerUserId,
            cashbackAccountRepository.findByUserId(customerUserId)
        )

        val cashbackRate = getCurrentCashbackRate()
        val earnedAmount = calculateEarnedCashback(orderTotal, cashbackRate)
        val newBalance = account.balance.add(earnedAmount)

        account.balance = newBalance
        cashbackAccountRepository.save(account)

        val transaction = CashbackTransaction(
            cashbackAccount = account,
            customer = customer,
            cashier = cashier,
            type = CashbackTransactionType.EARN,
            lookupMethod = lookupMethod,
            amount = earnedAmount,
            orderTotal = orderTotal,
            cashbackRateUsed = cashbackRate
        )

        cashbackTransactionRepository.save(transaction)

        return cashbackMapper.toOperationResponse(
            userId = customerUserId,
            transactionAmount = earnedAmount,
            newBalance = newBalance,
            message = "Cashback earned successfully"
        )
    }

    @Transactional
    override fun redeemCashback(request: RedeemCashbackRequest): CashbackOperationResponse {
        val customerUserId = request.customerUserId
            ?: throw CashbackValidationException("Customer user ID is required")

        val cashierUserId = request.cashierUserId
            ?: throw CashbackValidationException("Cashier user ID is required")

        val orderTotal = cashbackValidator.validatePositiveAmount(
            request.orderTotal,
            "Order total"
        )

        val lookupMethod = request.lookupMethod
            ?: throw CashbackValidationException("Lookup method is required")

        val customer = userRepository.findById(customerUserId).orElseThrow {
            CashbackValidationException("Customer not found for user ID: $customerUserId")
        }

        val cashier = userRepository.findById(cashierUserId).orElseThrow {
            CashbackValidationException("Cashier not found for user ID: $cashierUserId")
        }

        val account = cashbackValidator.validateAccountExists(
            customerUserId,
            cashbackAccountRepository.findByUserId(customerUserId)
        )

        cashbackValidator.validateRequestedRedeemAmount(request, account.balance)

        val redeemAmount = cashbackValidator.calculateRedeemableAmount(
            orderTotal = orderTotal,
            availableBalance = account.balance,
            requestedAmount = request.requestedAmount
        )

        cashbackValidator.validateSufficientBalance(account.balance, redeemAmount)
        cashbackValidator.validateRedeemAmountDoesNotExceedOrderTotal(orderTotal, redeemAmount)

        val newBalance = account.balance.subtract(redeemAmount)

        account.balance = newBalance
        cashbackAccountRepository.save(account)

        val transaction = CashbackTransaction(
            cashbackAccount = account,
            customer = customer,
            cashier = cashier,
            type = CashbackTransactionType.REDEEM,
            lookupMethod = lookupMethod,
            amount = redeemAmount,
            orderTotal = orderTotal,
            cashbackRateUsed = null
        )

        cashbackTransactionRepository.save(transaction)

        return cashbackMapper.toOperationResponse(
            userId = customerUserId,
            transactionAmount = redeemAmount,
            newBalance = newBalance,
            message = "Cashback redeemed successfully"
        )
    }

    override fun getTransactionHistory(userId: Long): List<CashbackTransactionResponse> {
        val account = cashbackValidator.validateAccountExists(
            userId,
            cashbackAccountRepository.findByUserId(userId)
        )

        return cashbackTransactionRepository
            .findAllByCashbackAccountIdOrderByCreatedAtDesc(
                account.id ?: throw CashbackOperationException("Cashback account ID is missing")
            )
            .map(cashbackMapper::toTransactionResponse)
    }

    private fun getCurrentCashbackRate(): BigDecimal {

        val cashbackRate = storeInfoService.getCashbackRate()

        return cashbackRate / BigDecimal(100)
    }

    private fun calculateEarnedCashback(
        orderTotal: BigDecimal,
        cashbackRate: BigDecimal
    ): BigDecimal {
        return orderTotal
            .multiply(cashbackRate)
            .setScale(2, RoundingMode.HALF_UP)
    }

    private fun resolveUserIdFromQr(qrCodeData: String): Long {
        val cleanedQr = qrCodeData.trim()

        if (cleanedQr.isBlank()) {
            throw CashbackValidationException("QR code data is required")
        }

        val payload = try {
            objectMapper.readValue(cleanedQr, QrPayload::class.java)
        } catch (ex: Exception) {
            throw CashbackValidationException("Invalid QR code format")
        }

        if (payload.type != "cashback") {
            throw CashbackValidationException("QR code is not a cashback QR")
        }

        val accountId = payload.accountId
            ?: throw CashbackValidationException("Cashback QR is missing accountId")

        val account = cashbackAccountRepository.findById(accountId).orElseThrow {
            CashbackValidationException("No cashback account found for account ID: $accountId")
        }

        return account.user?.id
            ?: throw CashbackOperationException("Cashback account user ID is missing")
    }
}