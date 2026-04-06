package com.oaknroast.frontend.ui.screens.admin.dataManagement


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun UsersManagementScreen(
    onBackClick: () -> Unit
) {
    ManagementScreenTemplate(
        title = "Users Management",
        description = "Manage users here.",
        onBackClick = onBackClick
    )
}


@Composable
fun CustomizationsManagementScreen(
    onBackClick: () -> Unit
) {
    ManagementScreenTemplate(
        title = "Customizations Management",
        description = "Manage customizations here.",
        onBackClick = onBackClick
    )
}

@Composable
fun CouponsManagementScreen(
    onBackClick: () -> Unit
) {
    ManagementScreenTemplate(
        title = "Coupons Management",
        description = "Manage coupons here.",
        onBackClick = onBackClick
    )
}

@Composable
fun StoreInfoManagementScreen(
    onBackClick: () -> Unit
) {
    ManagementScreenTemplate(
        title = "Store Info Management",
        description = "Manage store info here.",
        onBackClick = onBackClick
    )
}

@Composable
fun ManagementScreenTemplate(
    title: String,
    description: String,
    onBackClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Top
    ) {
        IconButton(onClick = onBackClick) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Back"
            )
        }

        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(top = 8.dp)
        )

        Text(
            text = description,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 12.dp)
        )
    }
}