package com.oaknroast.backend.adminAnalytics.controller

import com.oaknroast.backend.adminAnalytics.DTO.AllAnalyticsDTO
import com.oaknroast.backend.adminAnalytics.DTO.UserAnalyticsDTO
import com.oaknroast.backend.adminAnalytics.mapper.AdminAnalyticsMapper
import com.oaknroast.backend.adminAnalytics.service.AdminAnalyticsService
import com.oaknroast.backend.order.exception.InvalidOrderDataException
import com.oaknroast.backend.order.exception.InvalidOrderItemDataException
import com.oaknroast.backend.order.exception.OrderItemNotFoundException
import com.oaknroast.backend.order.exception.OrderNotFoundException
import com.oaknroast.backend.user.exception.UserNotFoundException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*
import java.nio.file.AccessDeniedException



@RestController
@RequestMapping("/adminAnalytics")
class AdminAnalyticsController(
    private val service: AdminAnalyticsService,
    private val mapper: AdminAnalyticsMapper
) {


//Returns all analytics
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/all")
    fun generateAnalytics(): ResponseEntity<AllAnalyticsDTO> {
        val dto = mapper.toAllAnalyticsDTO(
            totalSpending = service.getTotalSpending(),
            totalCashbackRedeem = service.getAllSpentCashback(),
            mostOrderedItem = service.getOverallMostOrderedItem(),
            itemOrderPopularity = service.getOrderItemCountInAllOrders(),
            eachCouponUsage = service.getOverallCouponUsage(),
            mostCommonOrder = service.getOverallMostCommonOrder()
        )

        return ResponseEntity.ok(dto)
    }


//Gets analytics for a single user
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{userId}")
    fun generateUserAnalytics(
        @PathVariable userId: Long
    ): ResponseEntity<UserAnalyticsDTO> {
        val dto = mapper.toUserAnalyticsDTO(
            totalSpending = service.getUserSpending(userId),
            redeemedCashbackTotal = service.getUserRedeemTotal(userId),
            mostOrderedItem = service.getUserMostOrderedItem(userId),
            individualCouponUsage = service.getUserCouponUsage(userId)
        )

        return ResponseEntity.ok(dto)
    }


    @ControllerAdvice
    class AdminAnalyticsExceptionHandler {


        @ExceptionHandler(UserNotFoundException::class)
        fun handleUserNotFound(ex: UserNotFoundException): ResponseEntity<String> {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ex.message ?: "User not found")
        }


        @ExceptionHandler(OrderNotFoundException::class)
        fun handleOrderNotFound(ex: OrderNotFoundException): ResponseEntity<String> {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ex.message ?: "Order not found")
        }

        @ExceptionHandler(OrderItemNotFoundException::class)
        fun handleOrderItemNotFound(ex: OrderItemNotFoundException): ResponseEntity<String> {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ex.message ?: "Order item not found")
        }

        /**
         * Handles exceptions of type InvalidOrderData*/
        @ExceptionHandler(InvalidOrderDataException::class)
        fun handleInvalidOrderDataException(ex: InvalidOrderDataException): ResponseEntity<String> {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ex.message ?: "Invalid order data")
        }


        @ExceptionHandler(InvalidOrderItemDataException::class)
        fun handleInvalidOrderItemDataException(ex: InvalidOrderItemDataException): ResponseEntity<String> {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ex.message ?: "Invalid order item data")
        }


        @ExceptionHandler(AccessDeniedException::class)
        fun handleAccessDenied(ex: AccessDeniedException): ResponseEntity<String> {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body("Access denied")
        }
    }
}