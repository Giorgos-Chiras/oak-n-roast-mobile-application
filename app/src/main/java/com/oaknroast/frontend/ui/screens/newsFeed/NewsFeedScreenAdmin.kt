package com.oaknroast.frontend.ui.screens.newsFeed

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.oaknroast.frontend.model.NewsFeedDTOs.NewsPostDTO
import com.oaknroast.frontend.ui.components.admin.SuccessDialog
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.newsFeed.DeleteNewsPostDialog
import com.oaknroast.frontend.ui.components.newsFeed.NewsPostEditorDialog
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OakOrange

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun NewsFeedScreenAdmin(
    viewModel: NewsFeedViewModel,
    onRefresh: () -> Unit = { viewModel.refresh() },
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()
    val successMessage by viewModel.successMessage.collectAsStateWithLifecycle()

    var showCreateDialog by remember { mutableStateOf(false) }
    var editingPost by remember { mutableStateOf<NewsPostDTO?>(null) }
    var deletingPost by remember { mutableStateOf<NewsPostDTO?>(null) }

    var showSuccessDialog by remember { mutableStateOf(false) }
    var successDialogTitle by remember { mutableStateOf("") }
    var successDialogMessage by remember { mutableStateOf("") }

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

    LaunchedEffect(successMessage) {
        successMessage?.let { message ->
            showCreateDialog = false
            editingPost = null
            deletingPost = null

            successDialogTitle = when {
                message.contains("created", ignoreCase = true) -> "Post Created"
                message.contains("edited", ignoreCase = true) -> "Post Updated"
                message.contains("updated", ignoreCase = true) -> "Post Updated"
                message.contains("deleted", ignoreCase = true) -> "Post Deleted"
                else -> "Success"
            }

            successDialogMessage = message
            showSuccessDialog = true
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .pullRefresh(pullRefreshState)
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
                TitleText(text = "News Feed")
            }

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
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                TitleText(
                                    text = "Couldn’t load posts",
                                    style = MaterialTheme.typography.headlineSmall
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                SubtitleText(
                                    text = state.message,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                PrimaryButton(
                                    text = "Retry",
                                    onClick = onRefresh
                                )
                            }
                        }
                    }
                }

                is NewsFeedUiState.Success -> {
                    val sortedItems = state.posts.sortedByDescending { it.createdAt }

                    if (sortedItems.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 24.dp),
                            contentAlignment = Alignment.TopStart
                        ) {
                            SubtitleText(text = "No news posts yet")
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(18.dp),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 4.dp,
                                bottom = 96.dp
                            )
                        ) {
                            items(
                                items = sortedItems,
                                key = { it.id }
                            ) { item ->
                                NewsFeedPostAdminCard(
                                    post = item,
                                    onEditClick = {
                                        viewModel.clearMessages()
                                        editingPost = item
                                    },
                                    onDeleteClick = {
                                        viewModel.clearMessages()
                                        deletingPost = item
                                    }
                                )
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

        Surface(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .size(64.dp),
            shape = CircleShape,
            color = OakOrange,
            shadowElevation = 8.dp,
            onClick = {
                viewModel.clearMessages()
                showCreateDialog = true
            }
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add post",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }

    if (showCreateDialog) {
        NewsPostEditorDialog(
            dialogTitle = "Create Post",
            confirmText = "Create",
            initialTitle = "",
            initialContent = "",
            initialURL = "",
            isSubmitting = isSubmitting,
            onDismiss = { showCreateDialog = false },
            onConfirm = { title, content, uri, _ ->
                viewModel.createPost(
                    title = title,
                    content = content,
                    mediaUri = uri
                )
            }
        )
    }

    editingPost?.let { item ->
        NewsPostEditorDialog(
            dialogTitle = "Edit Post",
            confirmText = "Save",
            initialTitle = item.title,
            initialContent = item.content,
            initialURL = item.uri,
            isSubmitting = isSubmitting,
            onDismiss = { editingPost = null },
            onConfirm = { title, content, uri, removeMedia ->
                val titleChange = title.takeIf { it != item.title }
                val contentChange = content.takeIf { it != item.content }

                viewModel.editPost(
                    id = item.id,
                    title = titleChange,
                    content = contentChange,
                    mediaUri = uri,
                    removeMedia = removeMedia
                )
            }
        )
    }

    deletingPost?.let { item ->
        DeleteNewsPostDialog(
            isDeleting = isSubmitting,
            onDismiss = { deletingPost = null },
            onConfirmDelete = {
                viewModel.deletePost(item.id)
                deletingPost = null
            }
        )
    }

    if (showSuccessDialog) {
        SuccessDialog(
            title = successDialogTitle,
            message = successDialogMessage,
            onDismiss = {
                showSuccessDialog = false
                viewModel.clearMessages()
            }
        )
    }
}


//// Preview with sample data
//@RequiresApi(Build.VERSION_CODES.O)
//@Preview(showBackground = true)
//@Composable
//fun NewsFeedScreenAdminPreview() {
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

//@Preview(showBackground = true)
//@Composable
//fun NewsFeedScreenAdminLoadingPreview() {
//    NewsFeedScreen(uiState = NewsFeedUiState.Loading)
//}
//
//@Preview(showBackground = true)
//@Composable
//fun NewsFeedScreenAdminErrorPreview() {
//    NewsFeedScreen(uiState = NewsFeedUiState.Error("Failed to load news"))
//}