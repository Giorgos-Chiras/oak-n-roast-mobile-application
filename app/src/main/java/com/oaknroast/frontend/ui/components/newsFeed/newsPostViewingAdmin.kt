package com.oaknroast.frontend.ui.components.newsFeed

// Sample composable component
import android.net.Uri
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import java.time.LocalDate
import com.oaknroast.frontend.R
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import java.io.File

@Composable
fun NewsFeedEntryAdmin(
    id: Long,
    title: String,
    content: String?,
    postedDate: LocalDate,
    lastEditedDate: LocalDate? = null,
    mediaURL: String? = null,
    modifier: Modifier = Modifier,
    onEdit: (id: Long, title: String?, content: String?, mediaUri: Uri?, removeMedia: Boolean) -> Unit,
    onDelete: (id: Long) -> Unit
) {
    val imageLoaderAllowGifPlayback = ImageLoader.Builder(LocalContext.current)
        .components {
            // Adds GIF decoder support
            add(GifDecoder.Factory())
        }
        .build()

    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    /* TODO: Steal ideas from other parts of the code:
        SuccessDialog.kt for success message (CouponManagementScreen.kt elaborates more)
        CouponManagementScreen.kt for more inspiration in UI (notably "Delete Coupon" )
    */
    // Store original values for change detection
    val initialTitle = remember(title) { title }
    val initialContent = remember(content) { content }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TitleText(
                    text = title
                )
                Row {
                    IconButton(onClick = { /* show edit dialog */ }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                    }
                    IconButton(onClick = { /* show delete dialog */ }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete")
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (content != null) {
                SubtitleText(
                    text = content
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Only show the media frame if mediaURL is provided
            if (!mediaURL.isNullOrEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.outline,
                            RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = mediaURL, // TODO: Append the mediaURL to the database's web location
                        contentDescription = "Content image",
                        imageLoader = imageLoaderAllowGifPlayback,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop,
                        placeholder = painterResource(id = R.drawable.pattern_bean),
                        error = painterResource(id = R.drawable.pattern_bean),
                        fallback = painterResource(id = R.drawable.pattern_bean)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Posted: ${postedDate.toString()}",
                    style = MaterialTheme.typography.bodySmall, // if defined, else use labelLarge
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = "Post ID: ${id}",
                    style = MaterialTheme.typography.bodySmall, // if defined, else use labelLarge
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                lastEditedDate?.let {
                    Text(
                        text = "Edited: ${it.toString()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (showEditDialog) {
                EditNewsPostDialog(
                    initialTitle = initialTitle,
                    initialContent = initialContent,
                    initialMediaUrl = mediaURL,
                    isSubmitting = false, // pass from parent when integrated
                    onDismiss = { showEditDialog = false },
                    onConfirm = { newTitle, newContent, mediaUri, removeMedia ->
                        val titleToSend = if (newTitle == initialTitle) null else newTitle
                        val contentToSend = if (newContent == initialContent) null else newContent
                        onEdit(id, titleToSend, contentToSend, mediaUri, removeMedia)
                        showEditDialog = false
                    }
                )
            }

            if (showDeleteDialog) {
                DeleteNewsPostDialog(
                    isDeleting = false, // pass loading state from parent if needed
                    onDismiss = { showDeleteDialog = false },
                    onConfirmDelete = {
                        onDelete(id)
                        showDeleteDialog = false
                    }
                )
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Preview

@Composable
fun NewsFeedEntryAdminPreview(){
    NewsFeedEntryAdmin(
        id = 3,
        title = "Title2 pogs",
        content = "Content that i yap about for shits and giggles-\n\nI am getting Deja Vu",
        postedDate = LocalDate.of(2025, 12, 25),
        // Comment lastEditedDate to test if appears
        lastEditedDate = LocalDate.of(2026, 4, 10),
        mediaURL = null,
        // Example URLs for media resources, uncomment to test
//        "https://cdn.discordapp.com/attachments/1489683306273575130/1489811015045742623/Khong_Co_Tieu_e139_1.gif?ex=69dc5221&is=69db00a1&hm=ee6a03951d727b7b264f6dee458cda72ffd4e89ce66e182a39ac29a51bf7ebb1&"
//        "https://cdn.discordapp.com/attachments/1037838301471707187/1492830354644402318/image.png?ex=69dcc21b&is=69db709b&hm=8abb5aced2659c17c3efb86f481171c07237cd21dd2f1d468d6e7f243bce256a&"
        onEdit = {_, _, _, _, _ ->},
        onDelete = {_ ->}
        )
}
