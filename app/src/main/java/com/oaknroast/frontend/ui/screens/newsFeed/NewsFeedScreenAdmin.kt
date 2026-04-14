package com.oaknroast.frontend.ui.screens.newsFeed

import OakHeader
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.model.CouponDTOs.DTO.CouponDTO
import com.oaknroast.frontend.model.NewsFeedDTOs.CreateNewsPostDTO
import com.oaknroast.frontend.ui.components.newsFeed.NewsFeedEntry
import java.time.LocalDate
import com.oaknroast.frontend.model.NewsFeedDTOs.NewsPostDTO
import com.oaknroast.frontend.ui.components.newsFeed.NewsFeedEntryAdmin
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.components.admin.SuccessDialog // Very convenient
import com.oaknroast.frontend.ui.components.admin.dataManagement.coupon.CouponEditorDialog
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.newsFeed.NewsPostEditorDialog
import com.oaknroast.frontend.ui.components.text.BodyText

@Composable
fun NewsFeedScreenAdmin(
    viewModel: NewsFeedViewModel,
    uiState: NewsFeedUiState = NewsFeedUiState.Loading,
    onRefresh: () -> Unit = {},
    modifier: Modifier = Modifier
) {

    var showCreateDialog by remember { mutableStateOf(false) }
    var editingPost by remember { mutableStateOf<NewsPostDTO?>(null) }
    var deletingPost by remember { mutableStateOf<Long?>(null) }

    var showSuccessDialog by remember { mutableStateOf(false) }
    var successDialogTitle by remember { mutableStateOf("") }
    var successDialogMessage by remember { mutableStateOf("") }

    /*
    TODO: Steal ideas from other parts of the code:
        -SuccessDialog.kt for success message (CouponManagementScreen.kt elaborates more)
        -CouponManagementScreen.kt for more inspiration in UI and operation-wise:
          - "Delete Coupon" AlertDialog UI
          - Look at how case-handling is done there
        - NewsFeedModernPopup.kt already stolen for fancy shadow-padding within frame
        - Make a generic version of EditNewsPostDialog.kt like CouponEditorDialog.kt for both adding
        and editing posts
    */

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            OakHeader()
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TitleText(
                    text = "News Feed",
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                IconButton(onClick = { showCreateDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Add")
                }
            }
            Spacer(modifier = Modifier.height(24.dp))

            when (val state = uiState) {
                is NewsFeedUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is NewsFeedUiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Error: ${state.message}")
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(onClick = onRefresh) { Text("Retry") }
                        }
                    }
                }
                is NewsFeedUiState.Success -> {
                    val sortedItems = state.posts.sortedByDescending { it.createdAt }
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        items(sortedItems) { item ->
                            NewsFeedEntryAdmin(
                                id = item.id,
                                title = item.title,
                                content = item.content,
                                postedDate = item.createdAt,
                                lastEditedDate = item.lastEditedAt,
                                mediaURL = item.uri,
                                onEdit = { id, title, content, postedDate, lastEditedDate, mediaURL ->
                                    editingPost = NewsPostDTO(
                                        id = id,
                                        title = title,
                                        content = content,
                                        createdAt = postedDate,
                                        lastEditedAt = lastEditedDate,
                                        uri = mediaURL
                                    )
                                },
                                onDelete = { id ->
                                    deletingPost = id
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    editingPost?.let { item ->
        NewsPostEditorDialog(
            dialogTitle = "Edit Post",
            confirmText = "Edit",
            initialTitle = item.title,
            initialContent = item.content,
            initialURL = item.uri,
            isSubmitting = viewModel.isSubmitting.value,
            onDismiss = {
                editingPost = null
            },
            onConfirm = {title, content, uri, removeMedia ->
                val titleChange = if(title != item.title) title else null
                val contentChange = if(content != item.content) content else null
                viewModel.editPost(
                    id = item.id,
                    title = titleChange,
                    content = contentChange,
                    mediaUri = uri,
                    removeMedia = removeMedia
                )
            }

        )
/*
        NewsPostEditorDialog(

//        viewModel.editPost(id, title, content, mediaUri, removeMedia)
        )
*/
    }

    deletingPost?.let { item ->
        AlertDialog(
            onDismissRequest = { deletingPost = null },
            containerColor = Color.White,
            title = { TitleText("Delete Post") },
            text = {
                BodyText("Are you sure you want to delete this post?")
            },
            confirmButton = {
                PrimaryButton(
                    text = "Delete",
                    onClick = {
                        viewModel.deletePost(item)
                        deletingPost = null
                    }
                )
            },
            dismissButton = {
                SecondaryButton(
                    text = "Cancel",
                    onClick = { deletingPost = null }
                )
            }
        )
    }

    if (showCreateDialog) {
        NewsPostEditorDialog(
            dialogTitle = "Create Post",
            confirmText = "Create",
            initialTitle = "",
            initialContent = "",
            initialURL = "",
            isSubmitting = viewModel.isSubmitting.value,
            onDismiss = {
                showCreateDialog = false
            },
            onConfirm = {title, content, uri, removeMedia ->
                viewModel.createPost(
                    title = title,
                    content = content,
                    mediaUri = uri
                )
            }

        )
        /*
                NewsPostEditorDialog(

                )
        */
    }

    LaunchedEffect(viewModel.successMessage.value) {
        viewModel.successMessage.value?.let { message ->
            editingPost = null // Redundant
            deletingPost = null // Redundant
            successDialogTitle = when {
                message.contains("created", ignoreCase = true) -> "Post Created"
                message.contains("updated", ignoreCase = true) -> "Post Updated"
                message.contains("deleted", ignoreCase = true) -> "Post Deleted"
                else -> "Success"
            }

            successDialogMessage = message
            showSuccessDialog = true
        }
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


// Preview with sample data
@Preview(showBackground = true)
@Composable
fun NewsFeedScreenAdminPreview() {
    val sampleNews = listOf(
        NewsPostDTO(
            id = 3,
            title = "New Menu Launch!",
            content = "We're excited to introduce our new seasonal drinks. Come try them today!",
            uri = "https://example.com/menu_launch.jpg",
            createdAt = LocalDate.of(2026, 4, 2),
            lastEditedAt = null
        ),
        NewsPostDTO(
            id = 2,
            title = "Holiday Hours",
            content = "Our hours will change during the upcoming holiday. Please plan accordingly.\n\nWe apologize for any inconvenience.",
            uri = null,
            createdAt = LocalDate.of(2026, 4, 5),
            lastEditedAt = LocalDate.of(2026, 4, 7)
        ),
        NewsPostDTO(
            id = 1,
            title = "Weekly Special",
            content = "Get 20% off all cold brews this week only!",
            uri = "https://example.com/special_animation.gif",
            createdAt = LocalDate.of(2026, 4, 1),
            lastEditedAt = null
        )
    )

    NewsFeedScreen(
        uiState = NewsFeedUiState.Success(sampleNews),
        onRefresh = { /* Preview-only no-op */ }
    )
}

@Preview(showBackground = true)
@Composable
fun NewsFeedScreenAdminLoadingPreview() {
    NewsFeedScreen(uiState = NewsFeedUiState.Loading)
}

@Preview(showBackground = true)
@Composable
fun NewsFeedScreenAdminErrorPreview() {
    NewsFeedScreen(uiState = NewsFeedUiState.Error("Failed to load news"))
}