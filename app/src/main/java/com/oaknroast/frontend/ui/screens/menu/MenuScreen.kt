package com.oaknroast.frontend.ui.screens.menu


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.model.CartItem
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.menu.CategoryFilterBar
import com.oaknroast.frontend.ui.components.menu.FloatingCartButton
import com.oaknroast.frontend.ui.components.menu.MenuGridItemCard
import com.oaknroast.frontend.ui.components.menu.MenuItemBottomSheetContent
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.screens.checkout.CartViewModel
import com.oaknroast.frontend.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuScreen(
    viewModel: MenuViewModel,
    cartViewModel: CartViewModel,
    onCartClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val cartItems by cartViewModel.cartItems.collectAsState()

    val filteredItems = viewModel.getFilteredItems()
    val categories = viewModel.getAvailableCategories()
    val cartCount = cartItems.sumOf { it.quantity }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        when {
            uiState.isLoading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = OakOrange
                )
            }

            uiState.error != null -> {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TitleText(
                        text = "Something went wrong",
                        color = TextPrimary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    SubtitleText(
                        text = uiState.error ?: "Unknown error",
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    PrimaryButton(
                        text = "Retry",
                        onClick = { viewModel.loadInitialData() },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Background)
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


        val sheetState = rememberModalBottomSheetState(
            skipPartiallyExpanded = true
        )

        ModalBottomSheet(
            onDismissRequest = { viewModel.clearSelectedItem() },
            sheetState = sheetState,
            containerColor = SurfaceWhite,
            contentColor = TextPrimary,
            dragHandle = {
                BottomSheetDefaults.DragHandle(
                    color = BorderMedium
                )
            }
        )
        {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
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
}