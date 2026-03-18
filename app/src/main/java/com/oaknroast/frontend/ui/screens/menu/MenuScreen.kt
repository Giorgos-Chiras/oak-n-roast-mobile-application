package com.oaknroast.frontend.ui.screens.menu


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.oaknroast.frontend.ui.components.menu.MenuGridItemCard
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height

import androidx.compose.material3.ModalBottomSheet

import androidx.compose.material3.ExperimentalMaterial3Api
import com.oaknroast.frontend.ui.components.menu.CategoryFilterRow
import com.oaknroast.frontend.ui.components.menu.FloatingCartButton
import com.oaknroast.frontend.ui.components.menu.MenuItemBottomSheetContent


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuScreen(
    viewModel: MenuViewModel = viewModel(),
    onCartClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val cartItems by viewModel.cartItems.collectAsState()

    val filteredItems = viewModel.getFilteredItems()
    val categories = viewModel.getAvailableCategories()
    val cartCount = cartItems.sumOf { it.quantity }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        when {
            uiState.isLoading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            uiState.error != null -> {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = uiState.error ?: "Unknown error",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(onClick = { viewModel.loadMenuItems() }) {
                        Text(
                            text = "Retry",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            else -> {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    CategoryFilterRow(
                        categories = categories,
                        selectedCategory = uiState.selectedCategory,
                        onCategorySelected = viewModel::selectCategory
                    )

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 12.dp,
                            top = 8.dp,
                            end = 12.dp,
                            bottom = 100.dp
                        ),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredItems) { item ->
                            MenuGridItemCard(
                                menuItem = item,
                                onClick = { viewModel.selectItem(item) }
                            )
                        }
                    }
                }
            }
        }

        if (cartCount > 0) {
            FloatingCartButton(
                itemCount = cartCount,
                onClick = onCartClick,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 20.dp, bottom = 90.dp)
            )
        }
    }

    uiState.selectedItem?.let { selectedItem ->
        ModalBottomSheet(
            onDismissRequest = { viewModel.clearSelectedItem() }
        ) {
            MenuItemBottomSheetContent(
                menuItem = selectedItem,
                onAddToCart = { customizations, quantity ->
                    viewModel.addToCart(selectedItem, customizations, quantity)
                    viewModel.clearSelectedItem()
                },
                onClose = { viewModel.clearSelectedItem() }
            )
        }
    }
}