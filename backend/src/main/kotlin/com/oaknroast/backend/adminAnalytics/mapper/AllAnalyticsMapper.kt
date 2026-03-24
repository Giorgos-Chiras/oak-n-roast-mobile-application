package com.oaknroast.backend.adminAnalytics.mapper

import com.oaknroast.backend.adminAnalytics.DTO.AllAnalyticsDTO
import com.oaknroast.backend.adminAnalytics.DTO.CouponSavings
import com.oaknroast.backend.adminAnalytics.DTO.OrderItemCount
import com.oaknroast.backend.adminAnalytics.DTO.OrderedItemSanitized
import com.oaknroast.backend.customization.model.Customization
import com.oaknroast.backend.menu.model.MenuItem
import org.springframework.stereotype.Service
import java.math.BigDecimal

@Service
class AllAnalyticsMapper(

) {

    fun toDTO(
        totSp: BigDecimal?,
        totCashRed: BigDecimal?,
        moi: MenuItem?,
        itemOrderPop: MutableList<OrderItemCount>,
        couponSepSaving: MutableList<CouponSavings>,
        mco: List<OrderedItemSanitized>
    ): AllAnalyticsDTO {

        // ..are the first 3 redundant actually? ....eh, whatever
        val totalSpending: BigDecimal? = totSp
        val totalCashbackRedeem: BigDecimal? = totCashRed
        val mostOrderedItem: MenuItem? = moi
        val itemOrderPopularity: MutableList<OrderItemCount> = mutableListOf<OrderItemCount>()
        val eachCouponSavings: MutableList<CouponSavings> = mutableListOf<CouponSavings>()
        val mostCommonOrder: MutableList<OrderedItemSanitized> = mutableListOf<OrderedItemSanitized>()

        for (itemPair in itemOrderPop) {
            itemOrderPopularity.add(Pair(itemPair.first, itemPair.second))
        }

        for (couponPair in couponSepSaving) {
            eachCouponSavings.add(Pair(couponPair.first, couponPair.second))
        }

        // temp values to help with DTO conversion
        val tempCustomizations: MutableList<Customization> = mutableListOf<Customization>()
        var tmpOIS: OrderedItemSanitized
        for (orderedItem in mco){
            tempCustomizations.clear()
            for (customization in orderedItem.customizations){
                tempCustomizations.add(customization)
            }
            tmpOIS = OrderedItemSanitized(orderedItem.menuItem, tempCustomizations, orderedItem.quantity)
            mostCommonOrder.add(tmpOIS)
        }
        return AllAnalyticsDTO(
            totalSpending,
            totalCashbackRedeem,
            mostOrderedItem,
            itemOrderPopularity,
            eachCouponSavings,
            mostCommonOrder
        )
    }
}