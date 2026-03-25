package com.oaknroast.backend.cashback.mapper

import com.oaknroast.backend.cashback.dto.response.CashbackAccountResponse
import com.oaknroast.backend.cashback.dto.response.CashbackLookupResponse
import com.oaknroast.backend.cashback.dto.response.CashbackOperationResponse
import com.oaknroast.backend.cashback.dto.response.CashbackPreviewResponse
import com.oaknroast.backend.cashback.dto.response.CashbackTransactionResponse
import com.oaknroast.backend.cashback.model.CashbackAccount
import com.oaknroast.backend.cashback.model.CashbackTransaction
import org.springframework.stereotype.Component
import java.math.BigDecimal
import com.oaknroast.backend.cashback.exception.CashbackOperationException

@Component
class CashbackMapper {

    fun toAccountResponse(account: CashbackAccount): CashbackAccountResponse {
        val accountId = account.id
            ?: throw CashbackOperationException("Cashback account ID is missing")

        val user = account.user
            ?: throw CashbackOperationException("Cashback account user is missing")

        val userId = user.id
            ?: throw CashbackOperationException("Cashback account user ID is missing")

        return CashbackAccountResponse(
            accountId = accountId,
            userId = userId,
            balance = account.balance
        )
    }

    fun toLookupResponse(account: CashbackAccount): CashbackLookupResponse {
        val user = account.user
            ?: throw CashbackOperationException("Cashback account user is missing")

        val userId = user.id
            ?: throw CashbackOperationException("Customer user ID is missing")

        return CashbackLookupResponse(
            userId = userId,
            customerName = user.fullName,
            phoneNumber = user.phoneNumber,
            availableBalance = account.balance
        )
    }

    fun toTransactionResponse(transaction: CashbackTransaction): CashbackTransactionResponse {
        val transactionId = transaction.id
            ?: throw CashbackOperationException("Cashback transaction ID is missing")

        val customer = transaction.customer
            ?: throw CashbackOperationException("Cashback transaction customer is missing")

        val customerUserId = customer.id
            ?: throw CashbackOperationException("Cashback transaction customer ID is missing")

        val type = transaction.type
            ?: throw CashbackOperationException("Cashback transaction type is missing")

        val lookupMethod = transaction.lookupMethod
            ?: throw CashbackOperationException("Cashback lookup method is missing")

        val createdAt = transaction.createdAt
            ?: throw CashbackOperationException("Cashback transaction creation time is missing")

        return CashbackTransactionResponse(
            transactionId = transactionId,
            customerUserId = customerUserId,
            cashierUserId = transaction.cashier?.id,
            type = type,
            lookupMethod = lookupMethod,
            amount = transaction.amount,
            orderTotal = transaction.orderTotal,
            cashbackRateUsed = transaction.cashbackRateUsed,
            createdAt = createdAt
        )
    }

    fun toOperationResponse(
        userId: Long,
        transactionAmount: BigDecimal,
        newBalance: BigDecimal,
        message: String
    ): CashbackOperationResponse {
        return CashbackOperationResponse(
            userId = userId,
            transactionAmount = transactionAmount,
            newBalance = newBalance,
            message = message
        )
    }

    fun toPreviewResponse(
        userId: Long,
        availableBalance: BigDecimal,
        redeemableAmount: BigDecimal
    ): CashbackPreviewResponse {
        return CashbackPreviewResponse(
            userId = userId,
            availableBalance = availableBalance,
            redeemableAmount = redeemableAmount,
            remainingBalance = availableBalance.subtract(redeemableAmount)
        )
    }
}