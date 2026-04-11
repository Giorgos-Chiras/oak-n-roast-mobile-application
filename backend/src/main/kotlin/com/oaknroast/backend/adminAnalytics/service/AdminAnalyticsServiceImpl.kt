package com.oaknroast.backend.adminAnalytics.service


import com.oaknroast.backend.adminAnalytics.DTO.OrderedItemSanitized
import com.oaknroast.backend.cashback.enums.CashbackTransactionType
import com.oaknroast.backend.cashback.repository.CashbackTransactionRepository
import com.oaknroast.backend.coupons.model.Coupon
import com.oaknroast.backend.coupons.repository.CouponTransactionRepository
import com.oaknroast.backend.menu.model.MenuItem
import com.oaknroast.backend.order.model.Order
import com.oaknroast.backend.order.model.OrderItem
import com.oaknroast.backend.order.repository.OrderItemRepository
import com.oaknroast.backend.order.repository.OrderRepository
import com.oaknroast.backend.user.exception.UserNotFoundException
import com.oaknroast.backend.user.repository.UserRepository
import org.springframework.stereotype.Service
import java.math.BigDecimal


@Service
class AdminAnalyticsServiceImpl(
    private val orderRepository: OrderRepository,
    private val orderItemRepository: OrderItemRepository,
    private val couponTransactionRepository: CouponTransactionRepository,
    private val cashbackTransactionRepository: CashbackTransactionRepository,
    private val userRepository: UserRepository
) : AdminAnalyticsService {

    override fun getTotalSpending(): BigDecimal {
        return orderRepository.findAll()
            .fold(BigDecimal.ZERO) { acc, order -> acc + order.finalAmount }
    }

    override fun getAllSpentCashback(): BigDecimal {
        return cashbackTransactionRepository.findAll()
            .filter { it.type == CashbackTransactionType.REDEEM }
            .fold(BigDecimal.ZERO) { acc, transaction -> acc + transaction.amount }
    }

    override fun getOverallMostOrderedItem(): MenuItem? {
        val counts = mutableMapOf<MenuItem, Long>()

        for (orderItem in orderItemRepository.findAll()) {
            counts[orderItem.menuItem] = (counts[orderItem.menuItem] ?: 0L) + orderItem.quantity.toLong()
        }

        return counts.maxByOrNull { it.value }?.key
    }

    override fun getOrderItemCountInAllOrders(): List<OrderItemCount> {
        val orderItems = itemRepository.findAll()

        val tempMap: MutableMap<MenuItem, Long> = mutableMapOf()

        for (orderItem in orderItems) {
            val menuItem = orderItem.menuItem
            tempMap[menuItem] = (tempMap[menuItem] ?: 0L) + orderItem.quantity.toLong()
        }

        return tempMap.entries
            .sortedByDescending { it.value }
            .map { (menuItem, count) ->
                Pair(
                    OrderedItemSanitized(
                        menuItem = menuItem,
                        customizations = emptyList(),
                        quantity = 0
                    ),
                    count
                )
            }
    }

    override fun getOverallCouponUsage(): List<Pair<Coupon, Long>> {
        val counts = mutableMapOf<Coupon, Long>()

        for (transaction in couponTransactionRepository.findAll()) {
            counts[transaction.coupon] = (counts[transaction.coupon] ?: 0L) + 1L
        }

        return counts.entries
            .sortedByDescending { it.value }
            .map { it.key to it.value }
    }

    override fun getOverallMostCommonOrder(): List<OrderedItemSanitized>? {
        val counts = mutableMapOf<List<OrderedItemSanitized>, Long>()

        for (order in orderRepository.findAll()) {
            val normalizedOrder = order.items
                .map {
                    OrderedItemSanitized(
                        menuItem = it.menuItem,
                        customizations = it.customizations.sortedBy { customization -> customization.id },
                        quantity = it.quantity
                    )
                }
                .sortedWith(
                    compareBy<OrderedItemSanitized> { it.menuItem.id ?: Long.MAX_VALUE }
                        .thenBy { it.quantity }
                        .thenBy { it.customizations.joinToString(",") { c -> c.id.toString() } }
                )

            counts[normalizedOrder] = (counts[normalizedOrder] ?: 0L) + 1L
        }

        return counts.maxByOrNull { it.value }?.key
    }

    override fun getUserSpending(userId: Long): BigDecimal {
        validateUserExists(userId)

        return orderRepository.findOrderByUserId(userId)
            .fold(BigDecimal.ZERO) { acc, order -> acc + order.finalAmount }
    }

    override fun getUserRedeemTotal(userId: Long): BigDecimal {
        validateUserExists(userId)

        return cashbackTransactionRepository.findByCustomerId(userId)
            .filter { it.type == CashbackTransactionType.REDEEM }
            .fold(BigDecimal.ZERO) { acc, transaction -> acc + transaction.amount }
    }

    override fun getUserMostOrderedItem(userId: Long): MenuItem? {
        validateUserExists(userId)

        val counts = mutableMapOf<MenuItem, Long>()
        val userOrderItems = getOrderItemsByUserId(userId)

        for (orderItem in userOrderItems) {
            counts[orderItem.menuItem] = (counts[orderItem.menuItem] ?: 0L) + orderItem.quantity.toLong()
        }

        return counts.maxByOrNull { it.value }?.key
    }

    override fun getUserCouponUsage(userId: Long): List<Pair<Coupon, Long>> {
        validateUserExists(userId)

        val counts = mutableMapOf<Coupon, Long>()

        for (transaction in couponTransactionRepository.findByUserId(userId)) {
            counts[transaction.coupon] = (counts[transaction.coupon] ?: 0L) + 1L
        }

        return counts.entries
            .sortedByDescending { it.value }
            .map { it.key to it.value }
    }

    private fun getOrderItemsByUserId(userId: Long): List<OrderItem> {
        val orders: List<Order> = orderRepository.findOrderByUserId(userId)

        return orders.flatMap { order ->
            orderItemRepository.findOrderItemsByOrderId(order.id!!)
        }
    }

    private fun validateUserExists(userId: Long) {
        val exists = userRepository.existsById(userId)
        if (!exists) {
            throw UserNotFoundException(userId)
        }
    }
}