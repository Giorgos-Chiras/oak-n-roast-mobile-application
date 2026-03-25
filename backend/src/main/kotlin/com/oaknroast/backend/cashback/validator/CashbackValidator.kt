package com.oaknroast.backend.cashback.validator


import com.oaknroast.backend.cashback.dto.request.RedeemCashbackRequest
import com.oaknroast.backend.cashback.model.CashbackAccount
import org.springframework.stereotype.Component
import java.math.BigDecimal
import com.oaknroast.backend.cashback.exception.CashbackAccountNotFoundException
import com.oaknroast.backend.cashback.exception.CashbackValidationException
import com.oaknroast.backend.cashback.exception.InsufficientCashbackBalanceException
import com.oaknroast.backend.cashback.exception.InvalidCashbackAmountException


@Component
class CashbackValidator {

    fun validateAccountExists(userId: Long, account: CashbackAccount?): CashbackAccount {
        return account ?: throw CashbackAccountNotFoundException(userId)
    }

    fun validatePositiveAmount(amount: BigDecimal?, fieldName: String): BigDecimal {
        if (amount == null) {
            throw InvalidCashbackAmountException("$fieldName is required")
        }

        if (amount <= BigDecimal.ZERO) {
            throw InvalidCashbackAmountException("$fieldName must be greater than zero")
        }

        return amount
    }

    fun validateSufficientBalance(balance: BigDecimal, amountToRedeem: BigDecimal) {
        if (balance < amountToRedeem) {
            throw InsufficientCashbackBalanceException(balance, amountToRedeem)
        }
    }

    fun validateRedeemAmountDoesNotExceedOrderTotal(
        orderTotal: BigDecimal,
        amountToRedeem: BigDecimal
    ) {
        if (amountToRedeem > orderTotal) {
            throw CashbackValidationException("Redeem amount cannot exceed order total")
        }
    }

    fun validateRequestedRedeemAmount(
        request: RedeemCashbackRequest,
        availableBalance: BigDecimal
    ) {
        val orderTotal = request.orderTotal
            ?: throw InvalidCashbackAmountException("Order total is required")

        if (orderTotal <= BigDecimal.ZERO) {
            throw InvalidCashbackAmountException("Order total must be greater than zero")
        }

        val requestedAmount = request.requestedAmount

        if (requestedAmount != null) {
            if (requestedAmount <= BigDecimal.ZERO) {
                throw InvalidCashbackAmountException(
                    "Requested redeem amount must be greater than zero"
                )
            }

            if (requestedAmount > availableBalance) {
                throw InsufficientCashbackBalanceException(
                    availableBalance,
                    requestedAmount
                )
            }

            if (requestedAmount > orderTotal) {
                throw CashbackValidationException(
                    "Requested redeem amount exceeds order total"
                )
            }
        }
    }

    fun calculateRedeemableAmount(
        orderTotal: BigDecimal,
        availableBalance: BigDecimal,
        requestedAmount: BigDecimal?
    ): BigDecimal {
        validatePositiveAmount(orderTotal, "Order total")

        return if (requestedAmount != null) {
            if (requestedAmount <= BigDecimal.ZERO) {
                throw InvalidCashbackAmountException(
                    "Requested redeem amount must be greater than zero"
                )
            }

            if (requestedAmount > availableBalance) {
                throw InsufficientCashbackBalanceException(
                    availableBalance,
                    requestedAmount
                )
            }

            if (requestedAmount > orderTotal) {
                throw CashbackValidationException(
                    "Requested redeem amount exceeds order total"
                )
            }

            requestedAmount
        } else {
            orderTotal.min(availableBalance)
        }
    }
}