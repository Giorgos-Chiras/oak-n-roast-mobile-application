package com.oaknroast.backend.adminAnalytics.controller

import com.oaknroast.backend.adminAnalytics.DTO.AllAnalyticsDTO
import com.oaknroast.backend.adminAnalytics.DTO.UserAnalyticsDTO
import com.oaknroast.backend.adminAnalytics.service.AdminAnalyticsService
import com.oaknroast.backend.order.exception.InvalidOrderDataException
import com.oaknroast.backend.order.exception.InvalidOrderItemDataException
import com.oaknroast.backend.order.exception.OrderItemNotFoundException
import com.oaknroast.backend.order.exception.OrderNotFoundException
import com.oaknroast.backend.order.mapper.OrderMapper
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*
import java.math.BigDecimal

@RestController
class AdminAnalyticsController(
    private val service: AdminAnalyticsService,
    private val mapper: OrderMapper,
) {

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/adminAnalytics/all")
    fun generateAnalytics(): ResponseEntity<AllAnalyticsDTO> {
        val totSpending = service.getTotalSpending()
        val totCashbackRedeem: BigDecimal = service.getAllSpentCashback()
        val moi = service.getOverallMostOrderedItem()
        val itemOrderPop = service.getOrderItemCountInAllOrders()
        val couponUsageStats = service.getOverallCouponUsage()
        val mco = service.getOverallMostCommonOrder()

        val AllAnalDTO = AllAnalyticsDTO(
            totSpending,
            totCashbackRedeem,
            moi,
            itemOrderPop,
            couponUsageStats,
            mco
        )

        return ResponseEntity.ok(AllAnalDTO)
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/adminAnalytics/{userID}")
    fun generateUserAnalytics(@PathVariable("userID") userID: String): ResponseEntity<UserAnalyticsDTO> {
        val totSpending = service.getUserSpending(userID.toLong())
        val cashbackRedeemed = service.getUserRedeemTotal(userID.toLong())
        val moi = service.getUserMostOrderedItem(userID.toLong())
        val individualCouponSavings = service.getUserCouponUsage(userID.toLong())

        val userAnalDTO = UserAnalyticsDTO(
            totSpending,
            cashbackRedeemed,
            moi,
            individualCouponSavings
        )
        return ResponseEntity.ok(userAnalDTO)
    }

    @ControllerAdvice
    class TaskExceptionHandler {

        @ExceptionHandler(OrderNotFoundException::class)
        fun handleOrderNotFound(ex: OrderNotFoundException): ResponseEntity<String> {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ex.message ?: "Order not found")
        }

        @ExceptionHandler(InvalidOrderDataException::class)
        fun handleInvalidOrderDataException(ex: InvalidOrderDataException): ResponseEntity<String> {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ex.message ?: "Invalid order data")
        }

        @ExceptionHandler(OrderItemNotFoundException::class)
        fun handleOrderItemNotFound(ex: OrderItemNotFoundException): ResponseEntity<String> {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ex.message ?: "Order item not found")
        }

        @ExceptionHandler(InvalidOrderItemDataException::class)
        fun handleInvalidOrderItemDataException(ex: InvalidOrderItemDataException): ResponseEntity<String> {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ex.message ?: "Invalid order item data")
        }

    }
}