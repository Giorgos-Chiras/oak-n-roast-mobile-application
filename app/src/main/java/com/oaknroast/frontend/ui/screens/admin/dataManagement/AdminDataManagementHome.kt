package com.oaknroast.frontend.ui.screens.admin.dataManagement

import OakHeader
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.repository.MenuItemRepository
import com.oaknroast.frontend.ui.components.admin.AdminManagementCard
import com.oaknroast.frontend.ui.components.admin.AdminManagementCardItem
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue


@Composable
internal fun AdminDataManagementHome(
    onUsersClick: () -> Unit,
    onMenuItemsClick: () -> Unit,
    onCustomizationsClick: () -> Unit,
    onCouponsClick: () -> Unit,
    onStoreInfoClick: () -> Unit
) {
    val managementItems = listOf(
        AdminManagementCardItem(
            title = "Users",
            subtitle = "View, edit, and manage customer accounts",
            icon = Icons.Default.People,
            onClick = onUsersClick
        ),
        AdminManagementCardItem(
            title = "Menu",
            subtitle = "Create, edit, enable, or remove menu items",
            icon = Icons.Default.Inventory2,
            onClick = onMenuItemsClick
        ),
        AdminManagementCardItem(
            title = "Customizations",
            subtitle = "Manage add-ons and assign them to items",
            icon = Icons.Default.Tune,
            onClick = onCustomizationsClick
        ),
        AdminManagementCardItem(
            title = "Coupons",
            subtitle = "Create, edit, and manage coupon availability",
            icon = Icons.Default.LocalOffer,
            onClick = onCouponsClick
        ),
        AdminManagementCardItem(
            title = "Store Info",
            subtitle = "View and update store information",
            icon = Icons.Default.Store,
            onClick = onStoreInfoClick
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text(
            text = "Data Management",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Choose what you want to manage",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp, bottom = 20.dp)
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(managementItems) { item ->
                AdminManagementCard(item = item)
            }
        }
    }
}