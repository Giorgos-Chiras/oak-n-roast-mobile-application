package com.oaknroast.frontend.ui.screens.admin.dataManagement

import OakHeader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.oaknroast.frontend.repository.CouponRepository
import com.oaknroast.frontend.repository.CustomizationRepository
import com.oaknroast.frontend.repository.MenuItemRepository
import com.oaknroast.frontend.repository.UserRepository
import com.oaknroast.frontend.ui.screens.admin.dataManagement.customization.CustomizationsManagementScreen
import com.oaknroast.frontend.ui.screens.admin.dataManagement.user.UsersDataManagementScreen

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun DataManagementScreen(
    menuItemRepository: MenuItemRepository,
    customizationRepository: CustomizationRepository,
    couponRepository: CouponRepository,
    userRepository: UserRepository
) {
    var currentSection by remember { mutableStateOf(AdminDataManagementSection.HOME) }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        when (currentSection) {

            AdminDataManagementSection.HOME -> {
                OakHeader()

                AdminDataManagementHome(
                    onUsersClick = { currentSection = AdminDataManagementSection.USERS },
                    onMenuItemsClick = { currentSection = AdminDataManagementSection.MENU_ITEMS },
                    onCustomizationsClick = { currentSection = AdminDataManagementSection.CUSTOMIZATIONS },
                    onCouponsClick = { currentSection = AdminDataManagementSection.COUPONS },
                    onStoreInfoClick = { currentSection = AdminDataManagementSection.STORE_INFO }
                )
            }

            AdminDataManagementSection.USERS -> {
                UsersDataManagementScreen(
                    repository = userRepository,
                    onBackClick = { currentSection = AdminDataManagementSection.HOME }
                )
            }

            AdminDataManagementSection.MENU_ITEMS -> {
                MenuItemsManagementScreen(
                    repository = menuItemRepository,
                    onBackClick = { currentSection = AdminDataManagementSection.HOME }
                )
            }

            AdminDataManagementSection.CUSTOMIZATIONS -> {
                CustomizationsManagementScreen(
                    repository = customizationRepository,
                    onBackClick = { currentSection = AdminDataManagementSection.HOME }
                )
            }

            AdminDataManagementSection.COUPONS -> {
                CouponsManagementScreen(
                    couponRepository = couponRepository,
                    userRepository = userRepository,
                    onBackClick = { currentSection = AdminDataManagementSection.HOME }
                )
            }

            AdminDataManagementSection.STORE_INFO -> {
                StoreInfoManagementScreen(
                    onBackClick = { currentSection = AdminDataManagementSection.HOME }
                )
            }
        }
    }
}