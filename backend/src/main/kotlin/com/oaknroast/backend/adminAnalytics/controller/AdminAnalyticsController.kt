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
import org.springframework.web.bind.annotation.*
import java.math.BigDecimal


@RestController
class AdminAnalyticsController(
    private val service: AdminAnalyticsService,
    private val mapper: OrderMapper
) {


    @GetMapping("/adminAnalytics/all")
    fun generateAnalytics(): ResponseEntity<AllAnalyticsDTO> {
        /* Function for all analytics:
            (1): totalSpending
            (2): totalCashbackRedeem
            (3): mostOrderedItem
            (4): itemOrderPopularity
            (5): eachCouponSavings
            (6): mostCommonOrder
        */

        // Get stats for (1)
        val totSpending = service.getTotalSpending()
        // Get stats for (2)
        val totCashbackRedeem: BigDecimal = service.getAllSpentCashback()
        // Get stats for (3)
        val moi = service.getOverallMostOrderedItem()
        // Get stats for (4)
        val itemOrderPop = service.getOrderItemCountInAllOrders()
        // Get stats for (5)
        val couponSavingsStats = service.getOverallCouponSavings()
        // Get stats for (6)
        val mco = service.getOverallMostCommonOrder()

        // Make into DTO
        val AllAnalDTO = AllAnalyticsDTO(
            totSpending,
            totCashbackRedeem,
            moi,
            itemOrderPop,
            couponSavingsStats,
            mco
        )


        return ResponseEntity.ok(AllAnalDTO)
    }


    @GetMapping("/adminAnalytics/{userID}")
    fun generateUserAnalytics(@PathVariable("userID") userID: String): ResponseEntity<UserAnalyticsDTO> {
        /* Function for user-specific analytics
            (1): totalSpending
            (2): RedeemedCashbackTotal
            (3): mostOrderedItem
            (4): individualCouponSavings
        */
        // Check if user exists
        // TODO: Add the user check (when it gets committed)
        // Get stats for (1)
        val totSpending = service.getUserSpending(userID.toLong())
        // Get stats for (2)
        val cashbackRedeemed = service.getUserRedeemTotal(userID.toLong())
        // Get stats for (3)
        val moi = service.getUserMostOrderedItem(userID.toLong())
        // Get stats for (4)
        val individualCouponSavings = service.getUserCouponSavings(userID.toLong())

        // Make into DTO
        val userAnalDTO = UserAnalyticsDTO(
            totSpending,
            cashbackRedeemed,
            moi,
            individualCouponSavings
        )
        return ResponseEntity.ok(userAnalDTO)
    }

    //EXCEPTIONS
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