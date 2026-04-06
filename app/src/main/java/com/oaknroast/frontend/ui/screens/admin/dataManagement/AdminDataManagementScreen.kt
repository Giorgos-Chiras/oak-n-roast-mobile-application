package com.oaknroast.frontend.ui.screens.admin.dataManagement

import OakHeader
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.oaknroast.frontend.repository.MenuItemRepository


@Composable
fun DataManagementScreen(
    menuItemRepository: MenuItemRepository
) {
    var currentSection by remember { mutableStateOf(AdminDataManagementSection.HOME) }
    OakHeader()

    Column(
        modifier = Modifier.fillMaxSize()
    ) {

        when (currentSection) {
            AdminDataManagementSection.HOME -> {
                AdminDataManagementHome(
                    onUsersClick = { currentSection = AdminDataManagementSection.USERS },
                    onMenuItemsClick = { currentSection = AdminDataManagementSection.MENU_ITEMS },
                    onCustomizationsClick = { currentSection = AdminDataManagementSection.CUSTOMIZATIONS },
                    onCouponsClick = { currentSection = AdminDataManagementSection.COUPONS },
                    onStoreInfoClick = { currentSection = AdminDataManagementSection.STORE_INFO }
                )
            }

            AdminDataManagementSection.USERS -> {
                UsersManagementScreen(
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
                    onBackClick = { currentSection = AdminDataManagementSection.HOME }
                )
            }

            AdminDataManagementSection.COUPONS -> {
                CouponsManagementScreen(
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