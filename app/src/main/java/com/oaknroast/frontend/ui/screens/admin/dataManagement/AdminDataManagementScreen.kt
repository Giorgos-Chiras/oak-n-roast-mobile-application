package com.oaknroast.frontend.ui.screens.admin.dataManagement

import OakHeader
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.oaknroast.frontend.repository.CustomizationRepository
import com.oaknroast.frontend.repository.MenuItemRepository
import com.oaknroast.frontend.ui.screens.admin.dataManagement.customization.CustomizationsManagementScreen

@Composable
fun DataManagementScreen(
    menuItemRepository: MenuItemRepository,
    customizationRepository: CustomizationRepository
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
                    repository = customizationRepository,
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