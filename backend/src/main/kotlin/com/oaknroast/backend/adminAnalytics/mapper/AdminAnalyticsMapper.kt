package com.oaknroast.backend.adminAnalytics.mapper
import com.oaknroast.backend.adminAnalytics.DTO.*
import com.oaknroast.backend.coupons.DTO.CouponDTO
import com.oaknroast.backend.coupons.model.Coupon
import com.oaknroast.backend.customization.DTO.CustomizationDTO
import com.oaknroast.backend.customization.model.Customization
import com.oaknroast.backend.menu.DTO.MenuItemDTO
import com.oaknroast.backend.menu.model.DrinkItem
import com.oaknroast.backend.menu.model.MenuItem
import org.springframework.stereotype.Service
import java.math.BigDecimal

@Service
class AdminAnalyticsMapper {

    fun toAllAnalyticsDTO(
        totalSpending: BigDecimal,
        totalCashbackRedeem: BigDecimal,
        mostOrderedItem: MenuItem?,
        itemOrderPopularity: List<Pair<OrderedItemSanitized, Long>>,
        eachCouponUsage: List<Pair<Coupon, Long>>,
        mostCommonOrder: List<OrderedItemSanitized>?
    ): AllAnalyticsDTO {
        return AllAnalyticsDTO(
            totalSpending = totalSpending,
            totalCashbackRedeem = totalCashbackRedeem,
            mostOrderedItem = mostOrderedItem?.let(::toMenuItemDTO),
            itemOrderPopularity = itemOrderPopularity.map { (item, count) ->
                OrderItemCountDTO(
                    item = toOrderedItemSanitizedDTO(item),
                    count = count
                )
            },
            eachCouponUsage = eachCouponUsage.map { (coupon, usageCount) ->
                CouponUsageDTO(
                    coupon = toCouponDTO(coupon),
                    usageCount = usageCount
                )
            },
            mostCommonOrder = mostCommonOrder?.map(::toOrderedItemSanitizedDTO)
        )
    }

    fun toUserAnalyticsDTO(
        totalSpending: BigDecimal,
        redeemedCashbackTotal: BigDecimal,
        mostOrderedItem: MenuItem?,
        individualCouponUsage: List<Pair<Coupon, Long>>
    ): UserAnalyticsDTO {
        return UserAnalyticsDTO(
            totalSpending = totalSpending,
            redeemedCashbackTotal = redeemedCashbackTotal,
            mostOrderedItem = mostOrderedItem?.let(::toMenuItemDTO),
            individualCouponUsage = individualCouponUsage.map { (coupon, usageCount) ->
                CouponUsageDTO(
                    coupon = toCouponDTO(coupon),
                    usageCount = usageCount
                )
            }
        )
    }

    fun toOrderedItemSanitizedDTO(item: OrderedItemSanitized): OrderedItemSanitizedDTO {
        return OrderedItemSanitizedDTO(
            menuItem = toMenuItemDTO(item.menuItem),
            customizations = item.customizations.map(::toCustomizationDTO),
            quantity = item.quantity
        )
    }

    fun toMenuItemDTO(menuItem: MenuItem): MenuItemDTO {
        val type = when (menuItem) {
            is DrinkItem -> "DRINK_ITEM"
            else -> "MENU_ITEM"
        }

        val customizations = when (menuItem) {
            is DrinkItem -> menuItem.availableCustomizations.map { it.name }
            else -> emptyList()
        }

        return MenuItemDTO(
            id = menuItem.id,
            name = menuItem.name,
            description = menuItem.description,
            basePrice = menuItem.basePrice,
            category = menuItem.category.name,
            type = type,
            customization = customizations,
            activeStatus = menuItem.activeStatus,
            imagePath = menuItem.imagePath
        )
    }

    fun toCustomizationDTO(customization: Customization): CustomizationDTO {
        return CustomizationDTO(
            id = customization.id,
            name = customization.name,
            price = customization.price,
            type = customization.type.name,
            activeStatus = customization.activeStatus
        )
    }

    fun toCouponDTO(coupon: Coupon): CouponDTO {
        return CouponDTO(
            id = coupon.id!!,
            name = coupon.name,
            description = coupon.description,
            type = coupon.type,
            redemptionDescription = coupon.redemptionDescription,
            valid = coupon.valid,
            expiryDate = coupon.expiryDate
        )
    }
}