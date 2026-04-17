package com.oaknroast.frontend.ui.screens.admin.dataManagement

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.admin.AdminManagementCard
import com.oaknroast.frontend.ui.components.admin.AdminManagementCardItem
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText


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
            title = "Store Info",
            subtitle = "View and update store information",
            icon = Icons.Default.Store,
            onClick = onStoreInfoClick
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
            title = "Users",
            subtitle = "View, edit, and manage customer accounts",
            icon = Icons.Default.People,
            onClick = onUsersClick
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(
            start = 24.dp,
            end = 24.dp,
            top = 24.dp,
            bottom = 12.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            TitleText(
                text = "Data Management"
            )
        }

        item {
            SubtitleText(
                text = "Choose what you want to manage",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(managementItems) { item ->
            AdminManagementCard(item = item)
        }
    }
}