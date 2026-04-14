package com.oaknroast.frontend.ui.screens.menu


import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.model.CartItem
import com.oaknroast.frontend.model.MenuItemCategory
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.menu.CategoryFilterBar
import com.oaknroast.frontend.ui.components.menu.MenuGridItemCard
import com.oaknroast.frontend.ui.components.menu.MenuItemBottomSheetContent
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TextField
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.screens.checkout.CartViewModel
import com.oaknroast.frontend.ui.theme.*


@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@Composable
fun MenuScreen(
    viewModel: MenuViewModel,
    cartViewModel: CartViewModel,
    onCartClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val cartItems by cartViewModel.cartItems.collectAsState()

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var isRefreshing by remember { mutableStateOf(false) }

    val enumCategoryOrder = remember {
        MenuItemCategory.entries.map { it.name }
    }

    val categories = remember(viewModel.getAvailableCategories()) {
        val allCategories = viewModel.getAvailableCategories()

        val withoutAll = allCategories.filterNot {
            it.equals("All", ignoreCase = true)
        }

        val sorted = withoutAll.sortedBy { category ->
            enumCategoryOrder.indexOf(category).takeIf { it >= 0 } ?: Int.MAX_VALUE
        }

        listOf("All") + sorted
    }

    val baseFilteredItems = viewModel.getFilteredItems()

    val filteredItems = remember(baseFilteredItems, searchQuery) {
        if (searchQuery.isBlank()) {
            baseFilteredItems
        } else {
            val query = searchQuery.trim().lowercase()
            baseFilteredItems.filter { item ->
                val nameMatches = item.name?.lowercase()?.contains(query) == true
                val descriptionMatches = item.description?.lowercase()?.contains(query) == true
                nameMatches || descriptionMatches
            }
        }
    }

    val cartCount = cartItems.sumOf { it.quantity }
    val cartTotal = cartItems.sumOf { item ->
        val customizationTotal = item.selectedCustomizations.sumOf { it.price }
        (item.basePrice + customizationTotal) * item.quantity
    }

    val cartVisible = cartCount > 0

    val pullRefreshState = rememberPullRefreshState(
        refreshing = isRefreshing,
        onRefresh = {
            isRefreshing = true
            viewModel.loadInitialData()
        }
    )

    LaunchedEffect(uiState.isLoading) {
        if (!uiState.isLoading) {
            isRefreshing = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .pullRefresh(pullRefreshState)
    ) {
        when {
            uiState.isLoading && !isRefreshing -> {
                LoadingState()
            }

            uiState.error != null -> {
                ErrorState(
                    error = uiState.error ?: "Unknown error",
                    onRetry = { viewModel.loadInitialData() }
                )
            }

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Background)
                ) {
                    Surface(
                        color = Background,
                        shadowElevation = 0.dp,
                        tonalElevation = 0.dp
                    ) {
                        Column {

                            Spacer(modifier = Modifier.height(4.dp))

                            CategoryFilterBar(
                                categories = categories,
                                selectedCategory = uiState.selectedCategory,
                                onCategorySelected = viewModel::selectCategory
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            TextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                label = "Search",
                                placeholder = "Search menu items",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                            )
                        }
                    }

                    Text(
                        text = "${filteredItems.size} items",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                    )

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            top = 4.dp,
                            end = 16.dp,
                            bottom = 120.dp
                        ),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        itemsIndexed(filteredItems) { index, item ->
                            val animatedOffset by animateIntAsState(
                                targetValue = 0,
                                animationSpec = tween(
                                    durationMillis = 300,
                                    delayMillis = (index * 40).coerceAtMost(400)
                                ),
                                label = "itemOffset"
                            )

                            MenuGridItemCard(
                                menuItem = item,
                                onClick = { viewModel.selectItem(item) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .offset(y = animatedOffset.dp)
                            )
                        }
                    }
                }
            }
        }

        PullRefreshIndicator(
            refreshing = isRefreshing,
            state = pullRefreshState,
            modifier = Modifier.align(Alignment.TopCenter),
            contentColor = OakOrange
        )

        AnimatedVisibility(
            visible = cartVisible,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .navigationBarsPadding(),
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
        ) {
            FloatingCartBar(
                itemCount = cartCount,
                total = cartTotal,
                onClick = onCartClick
            )
        }
    }

    uiState.selectedItem?.let { selectedItem ->
        val allowedCustomizations = viewModel.getAllowedCustomizationsForMenuItem(selectedItem)
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

        ModalBottomSheet(
            onDismissRequest = { viewModel.clearSelectedItem() },
            sheetState = sheetState,
            containerColor = SurfaceWhite,
            contentColor = TextPrimary,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(top = 12.dp, bottom = 4.dp)
                        .width(40.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(BorderMedium)
                )
            }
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


@Composable
private fun LoadingState() {
    Column(modifier = Modifier.fillMaxSize()) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(6) {
                ShimmerCard()
            }
        }
    }
}

@Composable
private fun ShimmerCard() {
    val shimmerColors = listOf(
        SurfaceWhite.copy(alpha = 0.6f),
        SurfaceWhite.copy(alpha = 0.2f),
        SurfaceWhite.copy(alpha = 0.6f)
    )
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            tween(durationMillis = 1200, easing = LinearEasing)
        ),
        label = "shimmerTranslate"
    )
    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = Offset(translateAnim - 200f, 0f),
        end = Offset(translateAnim, 0f)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(brush)
    )
}

@Composable
private fun ErrorState(error: String, onRetry: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            TitleText(
                text = "Something went wrong",
                color = TextPrimary
            )
            SubtitleText(
                text = error,
                color = TextSecondary,
            )
            Spacer(modifier = Modifier.height(4.dp))
            PrimaryButton(
                text = "Try Again",
                onClick = onRetry,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}


@Composable
private fun FloatingCartBar(
    itemCount: Int,
    total: Double,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = OakOrange,
        shadowElevation = 12.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color.White.copy(alpha = 0.25f)
            ) {
                Text(
                    text = "$itemCount",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Text(
                text = "View Cart",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Text(
                text = "€${"%.2f".format(total)}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
        }
    }
}