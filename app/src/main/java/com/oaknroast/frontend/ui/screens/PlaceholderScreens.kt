package com.oaknroast.frontend.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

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
fun HomeScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Home – Main Hub", style = MaterialTheme.typography.headlineMedium)
    }
}

@Composable
fun OrdersScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Orders", style = MaterialTheme.typography.headlineMedium)
    }
}

@Composable
fun AccountSettingsScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Account Settings", style = MaterialTheme.typography.headlineMedium)
    }
}