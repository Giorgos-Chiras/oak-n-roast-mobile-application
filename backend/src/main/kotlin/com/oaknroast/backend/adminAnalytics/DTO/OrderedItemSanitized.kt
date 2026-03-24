package com.oaknroast.backend.adminAnalytics.DTO

import com.oaknroast.backend.customization.model.Customization
import com.oaknroast.backend.menu.model.MenuItem

// The sole usage of this class is in case the shallow checks arent enough
class OrderedItemSanitized (
    val menuItem: MenuItem,
    val customizations: List<Customization>,
    val quantity: Int
){
    fun compare(target: OrderedItemSanitized): Boolean {
        if(menuItem == target.menuItem &&
            customizations == target.customizations &&
            quantity == target.quantity
            ) return true else return false
    }
}