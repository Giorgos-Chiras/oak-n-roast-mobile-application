package com.oaknroast.backend.adminAnalytics.service

import com.oaknroast.backend.adminAnalytics.DTO.CouponUsage
import com.oaknroast.backend.adminAnalytics.DTO.OrderItemCount
import com.oaknroast.backend.adminAnalytics.DTO.OrderedItemSanitized
import com.oaknroast.backend.adminAnalytics.mapper.AllAnalyticsMapper
import com.oaknroast.backend.adminAnalytics.mapper.UserAnalyticsMapper
import com.oaknroast.backend.cashback.enums.CashbackTransactionType
import com.oaknroast.backend.cashback.repository.CashbackTransactionRepository
import com.oaknroast.backend.coupons.model.Coupon
import com.oaknroast.backend.coupons.model.CouponTransaction
import com.oaknroast.backend.coupons.repository.CouponRepository
import com.oaknroast.backend.coupons.repository.CouponTransactionRepository
import com.oaknroast.backend.menu.exception.MenuItemNotFoundException
import com.oaknroast.backend.menu.model.MenuItem
import com.oaknroast.backend.menu.repository.MenuItemRepository
import com.oaknroast.backend.order.exception.OrderItemNotFoundException
import com.oaknroast.backend.order.exception.OrderNotFoundException
import com.oaknroast.backend.order.mapper.OrderItemMapper
import com.oaknroast.backend.order.model.Order
import com.oaknroast.backend.order.model.OrderItem
import com.oaknroast.backend.order.repository.OrderItemRepository
import com.oaknroast.backend.order.repository.OrderRepository
import com.oaknroast.backend.order.validator.OrderItemValidator
import com.oaknroast.backend.user.exception.UserNotFoundException
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import java.math.BigDecimal

@Service
class AdminAnalyticsServiceImpl
    (
    private val orderRepository: OrderRepository,
    private val itemRepository: OrderItemRepository,
    private val orderItemValidator: OrderItemValidator,
    //private val userValidator: userValidator,
    private val allAnalyticsMapper: AllAnalyticsMapper,
    private val userAnalyticsMapper: UserAnalyticsMapper,
    private val itemMapper: OrderItemMapper,
    private val itemValidator: OrderItemValidator,
    private val eventPublisher: ApplicationEventPublisher,
    private val menuItemRepository: MenuItemRepository,
    private val couponRep: CouponRepository,
    private val couponTransactionRep: CouponTransactionRepository,
    private val cashbackTransactionRep: CashbackTransactionRepository

) : AdminAnalyticsService {

    /** SHARED FUNCTION **/

    override fun getAllMenuItems(): List<MenuItem> {
        return menuItemRepository.findAll()
    }

    override fun getMenuItemById(id: Long?): MenuItem? {
        if(id==null)
            throw MenuItemNotFoundException(null)
        return menuItemRepository.findMenuItemById(id)
            .orElseThrow { MenuItemNotFoundException(id) }
    }


    /** ALL ANALYTICS FUNCTIONS **/


    override fun getTotalSpending(): BigDecimal {
        val orders = orderRepository.findAll()
        var total: BigDecimal = BigDecimal.ZERO
        for (order in orders) {
            total += order.finalAmount
        }
        return total
    }

    override fun getAllSpentCashback(): BigDecimal {
        val allCashbackTransactions = cashbackTransactionRep.findAll()
        var total: BigDecimal = BigDecimal.ZERO


        for (transaction in allCashbackTransactions)
            if (transaction.type == CashbackTransactionType.REDEEM)
                total += transaction.amount

        return total
    }

    override fun getOverallMostOrderedItem(): MenuItem? {
        val orderItems = itemRepository.findAll()

        val tempMap: MutableMap<MenuItem, Long> = mutableMapOf<MenuItem, Long>()
        var highestCount: Long = 1L // Tracker of highest occurrences
        var moi: MenuItem? = null
        var tmp: MenuItem
        for (orderItem in orderItems) {
            tmp = orderItem.menuItem
            if (!tempMap.containsKey(tmp)){
                tempMap[tmp] = 1L
                if(moi === null){
                    moi = tmp
                    highestCount = orderItem.quantity.toLong()
                }
            } else{
                tempMap[tmp] = tempMap[tmp]!! + orderItem.quantity.toLong()
                if (tempMap[tmp]!! > highestCount) {
                    highestCount = tempMap[tmp]!!
                    moi = tmp
                }
            }
        }
        return moi
    }

    override fun getOrderItemCountInAllOrders(): List<OrderItemCount>{
        val orderItems: List<OrderItem> = itemRepository.findAll()

        // Count all occurrences of items in the orders
        val tempMap: MutableMap<OrderedItemSanitized, Long> = mutableMapOf<OrderedItemSanitized, Long>()
        var tmp: OrderedItemSanitized
        for (orderItem in orderItems) {
            tmp = OrderedItemSanitized(
                orderItem.menuItem,
                orderItem.customizations,
                orderItem.quantity
            )
            if (!tempMap.containsKey(tmp)) {
                // If menuItem wasnt tracked before, track it
                tempMap[tmp] = orderItem.quantity.toLong()
            }
            else {
                // Apparently Kotlin doesnt like me not initializing values beforehand, so i have to affirm it its not nullable
                tempMap[tmp]!!.plus(orderItem.quantity.toLong())
            }
        }
        // VERY CONVENIENTLY toList returns it as a list of pairs, thank you typealias
        return tempMap.toList()
    }

    override fun getOverallCouponUsage(): List<CouponUsage> {
        val allCouponTransactions: List<CouponTransaction> = couponTransactionRep.findAll()

        val tempMap: MutableMap<Coupon, Long> = mutableMapOf<Coupon, Long>()
        for (couponTrans in allCouponTransactions) {
            if (!tempMap.containsKey(couponTrans.coupon)) {
                // If the coupon wasnt tracked before, track it
                tempMap[couponTrans.coupon] = 1L
            }
            else {
                // Apparently Kotlin doesnt like me not initializing values beforehand, so i have to affirm it its not nullable
                tempMap[couponTrans.coupon]!!.plus(1L)
            }
        }
        // VERY CONVENIENTLY toList returns it as a list of pairs, thank you typealias
        return tempMap.toList()
    }

    override fun getOverallMostCommonOrder(): List<OrderedItemSanitized>? {
        val orderLists: List<Order> = orderRepository.findAll()

        // Oh lawd
        val tempMap: MutableMap<List<OrderedItemSanitized>, Long> = mutableMapOf()
        var highestCount: Long = 1L
        var mco: List<OrderedItemSanitized>? = null
        val tmp: MutableList<OrderedItemSanitized> = mutableListOf<OrderedItemSanitized>()

        for (orderList in orderLists) {
            // Sanitization/list extraction
            tmp.clear()
            for (item in orderList.items) {
                tmp.add(OrderedItemSanitized(item.menuItem,
                    item.customizations,
                    item.quantity)
                )
            }

            if (!tempMap.containsKey(tmp)) { // i PRAY that this calls .equals (==) to do a shallow check
                tempMap[tmp] = 1L
                if (mco === null) mco = tmp // edge-case handling
            } else {
                tempMap[tmp] = tempMap[tmp]!! + 1L
                // uhh... not exactly sure what IntelliJ is cooking, but i need the recipe
                tempMap[tmp]?.let { if (it > highestCount) highestCount = tempMap[tmp]!! }
            }
        }
        return mco
    }

    /** USER ANALYTICS FUNCTIONS **/

    override fun getOrdersByUserId(userId: Long?): List<Order> {
        if (userId==null){
            throw OrderNotFoundException(0)
        }
        // TODO: Add user validation
        val orders: List<Order> = orderRepository.findOrderByUserId(userId)

        return orders

    }
    override fun getCouponsByUserId(userId: Long?): List<Coupon> {
        TODO("Not yet implemented")
    }

    override fun getOrderItemsByUserId(userId: Long?): List<OrderItem> {
        if (userId==null){
            throw OrderItemNotFoundException(0)
        }
        // TODO: Add user validation
        val orders: List<Order> = orderRepository.findOrderByUserId(userId)
        val orderItems: MutableList<OrderItem> = mutableListOf<OrderItem>()
        var tmp: List<OrderItem>
        for (order in orders) {
            // I dislike this workaround
            tmp = itemRepository.findOrderItemsByOrderId(order.id!!)
            for (item in tmp) {
                orderItems.add(item)
            }
        }
        return orderItems
    }

    override fun getUserSpending(userId: Long?): BigDecimal {
        if (userId==null){
            throw UserNotFoundException(0)
        }
        // TODO: Add user validation
        val orders: List<Order> = getOrdersByUserId(userId)
        var total: BigDecimal = BigDecimal.ZERO
        for (order in orders) {
            total += order.finalAmount
        }
        return total
    }

    override fun getUserRedeemTotal(userId: Long?): BigDecimal {
        TODO("Not yet implemented")
    }

    override fun getUserMostOrderedItem(userId: Long?): MenuItem? {
        if (userId==null){
            throw UserNotFoundException(0)
        }
        // TODO: Add user validation
        val orderItems: List<OrderItem> = getOrderItemsByUserId(userId)

        // Count all occurrences of items in the menu and track the most common one
        val tempMap: MutableMap<MenuItem, Long> = mutableMapOf()
        var highestCount: Long = 1L // Tracker of highest occurrences
        var moi: MenuItem? = null
        for (orderItem in orderItems) {
            if (!tempMap.containsKey(orderItem.menuItem)) {
                // If menuItem wasnt tracked before, track it
                tempMap[orderItem.menuItem] = orderItem.quantity.toLong()
                if (moi === null){ // Edge case handling
                    moi = orderItem.menuItem
                    highestCount = orderItem.quantity.toLong()
                }
            }
            else {
                // Apparently Kotlin doesnt like me not initializing values beforehand, so i have to affirm it its not nullable
                tempMap[orderItem.menuItem]!!.plus(orderItem.quantity.toLong())
                if(tempMap[orderItem.menuItem]!! > highestCount){
                    highestCount = tempMap[orderItem.menuItem]!!
                    moi = orderItem.menuItem
                }
            }
        }
        return moi
    }

    override fun getUserCouponUsage(userId: Long?): List<CouponUsage> {
        if (userId==null){
            throw UserNotFoundException(0)
        }
        // TODO: Add user validation
        val userCouponTransactions: List<CouponTransaction> = couponTransactionRep.findByUserId(userId)

        val tempMap: MutableMap<Coupon, Long> = mutableMapOf<Coupon, Long>()
        for (couponTrans in userCouponTransactions) {
            if (!tempMap.containsKey(couponTrans.coupon)) {
                // If the coupon wasnt tracked before, track it
                tempMap[couponTrans.coupon] = 1L
            }
            else {
                // Apparently Kotlin doesnt like me not initializing values beforehand, so i have to affirm it its not nullable
                tempMap[couponTrans.coupon]!!.plus(1L)
            }
        }
        // VERY CONVENIENTLY toList returns it as a list of pairs, thank you typealias
        return tempMap.toList()
    }
}