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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width

import androidx.compose.material3.ModalBottomSheet

import androidx.compose.material3.ExperimentalMaterial3Api
import com.oaknroast.frontend.model.CartItem
import com.oaknroast.frontend.ui.components.menu.CategoryFilterBar
import com.oaknroast.frontend.ui.components.menu.FloatingCartButton
import com.oaknroast.frontend.ui.components.menu.MenuGridItemCard
import com.oaknroast.frontend.ui.components.menu.MenuItemBottomSheetContent
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.screens.checkout.CartViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuScreen(
    cartViewModel: CartViewModel,
    viewModel: MenuViewModel = viewModel(),
    onCartClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val cartItems by cartViewModel.cartItems.collectAsState()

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
                    SubtitleText(text = uiState.error ?: "Unknown error")

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(onClick = { viewModel.loadInitialData() }) {
                        SubtitleText(
                            text = "Retry",
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }

            else -> {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    CategoryFilterBar(
                        categories = categories,
                        selectedCategory = uiState.selectedCategory,
                        onCategorySelected = viewModel::selectCategory
                    )

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            top = 8.dp,
                            end = 16.dp,
                            bottom = 100.dp
                        ),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(filteredItems) { item ->
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                MenuGridItemCard(
                                    menuItem = item,
                                    onClick = { viewModel.selectItem(item) },
                                    modifier = Modifier.width(160.dp)
                                )
                            }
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
                    .padding(end = 18.dp, bottom = 14.dp)
                    .navigationBarsPadding()
            )
        }
    }

    uiState.selectedItem?.let { selectedItem ->
        val allowedCustomizations = viewModel.getAllowedCustomizationsForMenuItem(selectedItem)

        ModalBottomSheet(
            onDismissRequest = { viewModel.clearSelectedItem() }
        ) {
            MenuItemBottomSheetContent(
                menuItem = selectedItem,
                availableCustomizations = allowedCustomizations,
                onAddToCart = { customizations, quantity, note ->
                    val itemId = selectedItem.id ?: return@MenuItemBottomSheetContent
                    val itemName = selectedItem.name ?: return@MenuItemBottomSheetContent

                    cartViewModel.addToCart(
                        CartItem(
                            menuItemId = itemId,
                            name = itemName,
                            imagePath = selectedItem.imagePath,
                            basePrice = selectedItem.basePrice,
                            selectedCustomizations = customizations,
                            quantity = quantity,
                            note = note
                        )
                    )

                    viewModel.clearSelectedItem()
                },
                onClose = { viewModel.clearSelectedItem() }
            )
        }

    }
}