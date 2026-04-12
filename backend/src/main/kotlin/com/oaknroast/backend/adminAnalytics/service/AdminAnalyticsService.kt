package com.oaknroast.backend.adminAnalytics.service


import com.oaknroast.backend.adminAnalytics.DTO.OrderedItemSanitized
import com.oaknroast.backend.coupons.model.Coupon
import com.oaknroast.backend.menu.model.MenuItem
import java.math.BigDecimal

interface AdminAnalyticsService {

      fun getTotalSpending(): BigDecimal
      fun getAllSpentCashback(): BigDecimal
      fun getOverallMostOrderedItem(): MenuItem?
      fun getOrderItemCountInAllOrders(): List<Pair<OrderedItemSanitized, Long>>
      fun getOverallCouponUsage(): List<Pair<Coupon, Long>>
      fun getOverallMostCommonOrder(): List<OrderedItemSanitized>?

      fun getUserSpending(userId: Long): BigDecimal
      fun getUserRedeemTotal(userId: Long): BigDecimal
      fun getUserMostOrderedItem(userId: Long): MenuItem?
      fun getUserCouponUsage(userId: Long): List<Pair<Coupon, Long>>
}