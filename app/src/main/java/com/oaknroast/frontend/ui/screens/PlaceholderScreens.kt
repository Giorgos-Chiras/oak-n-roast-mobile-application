package com.oaknroast.frontend.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton

@Composable
fun NewsFeedScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("News Feed", style = MaterialTheme.typography.headlineMedium)
    }
}

@Composable
fun StoreInfoScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Store Info", style = MaterialTheme.typography.headlineMedium)
    }
}



@Composable
fun AccountSettingsScreen(
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Account Settings",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(32.dp))

        PrimaryButton(
            text = "Logout",
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth(0.7f)
        )
    }
}

@Composable
fun AdminNewsFeedScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "News Post",
            style = MaterialTheme.typography.headlineMedium
        )
    }
}



@Composable
fun AnalyticsScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Analytics",
            style = MaterialTheme.typography.headlineMedium
        )
    }
}

@Composable
fun DataManagementScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Data Management",
            style = MaterialTheme.typography.headlineMedium
        )
    }
}


