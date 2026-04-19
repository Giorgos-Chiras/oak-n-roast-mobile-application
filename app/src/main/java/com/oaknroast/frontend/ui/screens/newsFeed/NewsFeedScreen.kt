package com.oaknroast.frontend.ui.screens.newsFeed

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OakOrange

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@Composable
fun NewsFeedScreen(
    viewModel: NewsFeedViewModel,
    onRefresh: () -> Unit = { viewModel.refresh() },
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var isRefreshing by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.ensureLoaded()
    }

    val pullRefreshState = rememberPullRefreshState(
        refreshing = isRefreshing,
        onRefresh = {
            isRefreshing = true
            onRefresh()
        }
    )

    LaunchedEffect(uiState) {
        if (isRefreshing && uiState !is NewsFeedUiState.Loading) {
            isRefreshing = false
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .pullRefresh(pullRefreshState)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {

            when (val state = uiState) {
                is NewsFeedUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = OakOrange)
                    }
                }

                is NewsFeedUiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WarningAmber,
                                    contentDescription = null,
                                    tint = OakOrange,
                                    modifier = Modifier.size(36.dp)
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                TitleText(text = "Couldn’t load updates")

                                Spacer(modifier = Modifier.height(6.dp))

                                SubtitleText(
                                    text = state.message,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                Button(
                                    onClick = onRefresh,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = OakOrange
                                    )
                                ) {
                                    Text("Try again")
                                }
                            }
                        }
                    }
                }

                is NewsFeedUiState.Success -> {
                    val sortedItems = remember(state.posts) {
                        state.posts.sortedByDescending { it.createdAt }
                    }

                    if (sortedItems.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Article,
                                        contentDescription = null,
                                        tint = OakOrange,
                                        modifier = Modifier.size(40.dp)
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    TitleText(text = "No posts yet")

                                    Spacer(modifier = Modifier.height(6.dp))

                                    SubtitleText(
                                        text = "New announcements and updates will appear here.",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            contentPadding = PaddingValues(
                                start = 20.dp,
                                end = 20.dp,
                                top = 4.dp,
                                bottom = 24.dp
                            )
                        ) {
                            items(
                                items = sortedItems,
                                key = { it.id }
                            ) { item ->
                                NewsFeedPostCard(post = item)
                            }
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
    }
}

//
//// Preview with sample data
//@Preview(showBackground = true)
//@Composable
//fun NewsFeedScreenPreview() {
//    val sampleNews = listOf(
//        NewsPostDTO(
//            id = 3,
//            title = "New Menu Launch!",
//            content = "We're excited to introduce our new seasonal drinks. Come try them today!",
//            uri = "https://example.com/menu_launch.jpg",
//            createdAt = LocalDate.of(2026, 4, 2),
//            lastEditedAt = null
//        ),
//        NewsPostDTO(
//            id = 2,
//            title = "Holiday Hours",
//            content = "Our hours will change during the upcoming holiday. Please plan accordingly.\n\nWe apologize for any inconvenience.",
//            uri = null,
//            createdAt = LocalDate.of(2026, 4, 5),
//            lastEditedAt = LocalDate.of(2026, 4, 7)
//        ),
//        NewsPostDTO(
//            id = 1,
//            title = "Weekly Special",
//            content = "Get 20% off all cold brews this week only!",
//            uri = "https://example.com/special_animation.gif",
//            createdAt = LocalDate.of(2026, 4, 1),
//            lastEditedAt = null
//        )
//    )
//
//    NewsFeedScreen(
//        uiState = NewsFeedUiState.Success(sampleNews),
//        onRefresh = { /* Preview-only no-op */ }
//    )
//}
//
//@Preview(showBackground = true)
//@Composable
//fun NewsFeedScreenLoadingPreview() {
//    NewsFeedScreen(uiState = NewsFeedUiState.Loading)
//}
//
//@Preview(showBackground = true)
//@Composable
//fun NewsFeedScreenErrorPreview() {
//    NewsFeedScreen(uiState = NewsFeedUiState.Error("Failed to load news"))
//}