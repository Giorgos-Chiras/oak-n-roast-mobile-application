package com.oaknroast.backend.adminAnalytics.service

import com.oaknroast.backend.adminAnalytics.DTO.CouponSavings
import com.oaknroast.backend.adminAnalytics.DTO.OrderItemCount
import com.oaknroast.backend.adminAnalytics.DTO.OrderedItemSanitized
import com.oaknroast.backend.coupons.model.Coupon
import com.oaknroast.backend.menu.model.MenuItem
import com.oaknroast.backend.order.model.Order
import com.oaknroast.backend.order.model.OrderItem
import java.math.BigDecimal

interface AdminAnalyticsService {


      /** SHARED FUNCTION **/

      fun getAllMenuItems(): List<MenuItem>
      fun getMenuItemById(id: Long?): MenuItem?

      /** ALL ANALYTICS FUNCTIONS **/

      fun getTotalSpending(): BigDecimal
      fun getAllSpentCashback(): BigDecimal
      fun getOverallMostOrderedItem(): MenuItem?
      fun getOrderItemCountInAllOrders(): List<OrderItemCount>
      fun getOverallCouponSavings(): List<CouponSavings>
      fun getOverallMostCommonOrder(): List<OrderedItemSanitized>?

      /** USER ANALYTICS FUNCTIONS **/
      fun getOrdersByUserId(userId: Long?): List<Order>
      fun getCouponsByUserId(userId: Long?): List<Coupon>
      fun getOrderItemsByUserId(userId: Long?): List<OrderItem>
      fun getUserSpending(userId: Long?): BigDecimal
      fun getUserRedeemTotal(userId: Long?): BigDecimal
      fun getUserMostOrderedItem(userId: Long?): MenuItem?
      fun getUserCouponSavings(userId: Long?): List<CouponSavings>
}