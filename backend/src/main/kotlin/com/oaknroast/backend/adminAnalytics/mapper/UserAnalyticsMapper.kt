package com.oaknroast.backend.adminAnalytics.mapper

import com.oaknroast.backend.adminAnalytics.DTO.CouponSavings
import com.oaknroast.backend.adminAnalytics.DTO.UserAnalyticsDTO
import com.oaknroast.backend.menu.model.MenuItem
import org.springframework.stereotype.Service
import java.math.BigDecimal

@Service
class UserAnalyticsMapper(

    ) {

    fun toDTO(
        totSp: BigDecimal?,
        redCashTot: BigDecimal?,
        moi: MenuItem?,
        couponIndSavings: List<CouponSavings>
    ): UserAnalyticsDTO {

        val totalSpending: BigDecimal? = totSp
        val redeemedCashbackTotal: BigDecimal? = redCashTot
        val mostOrderedItem: MenuItem? = moi
        val individualCouponSavings: MutableList<CouponSavings> = mutableListOf<CouponSavings>()

        for (couponPair in couponIndSavings) {
            individualCouponSavings.add(Pair(couponPair.first, couponPair.second))
        }

        return UserAnalyticsDTO(
            totalSpending,
            redeemedCashbackTotal,
            mostOrderedItem,
            individualCouponSavings
        )
    }
}