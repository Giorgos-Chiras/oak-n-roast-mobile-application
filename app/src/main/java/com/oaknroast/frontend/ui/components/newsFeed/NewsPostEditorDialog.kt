package com.oaknroast.frontend.ui.components.newsFeed


import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import com.oaknroast.frontend.R
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TextField
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.ui.theme.TextPrimary

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun NewsPostEditorDialog(
    dialogTitle: String,
    confirmText: String,
    initialTitle: String,
    initialContent: String?,
    initialURL: String?,
    isSubmitting: Boolean, // uiState.isSubmitting
    onDismiss: () -> Unit,
    onConfirm: (
        title: String,
        context: String?,
        uri: Uri?,
        removeMedia: Boolean
    ) -> Unit
) {
    var title by remember { mutableStateOf(initialTitle) }
    var content by remember { mutableStateOf(initialContent) }
    var selectedFileUri by remember { mutableStateOf<Uri?>(null) }
    var removeMedia by remember { mutableStateOf(!initialURL.isNullOrEmpty()) }
    var submitWithoutTitle by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        selectedFileUri = uri
        removeMedia = false // picking a new file overrides removal intent
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp),
            shape = RoundedCornerShape(28.dp),
            color = Color.White,
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        TitleText(text = dialogTitle)
                        Spacer(modifier = Modifier.height(4.dp))
                        SubtitleText(
                            text = if (dialogTitle.contains("Edit", ignoreCase = true)) {
                                "Edit news post"
                            } else {
                                "Create news post"
                            }
                        )
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = OakOrange
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                NewsFeedModernPopup {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        TextField(
                            value = title,
                            onValueChange = {
                                title = it
                                submitWithoutTitle = false
                            },
                            label = "Title",
                            modifier = Modifier.fillMaxWidth()
                        )

                        TextField(
                            value = content ?: "",
                            onValueChange = {
                                content = it
                            },
                            label = "Message (optional)",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    SubtitleText(text = "Media (optional)", color = TextPrimary)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SecondaryButton(
                            text = "Choose Image/GIF",
                            onClick = { launcher.launch("image/*") },
                            modifier = Modifier.weight(1f)
                        )
                        if (!removeMedia) {
                            SecondaryButton(
                                text = "Remove Media",
                                onClick = {
                                    removeMedia = true
                                    selectedFileUri = null
                                },
                                modifier = Modifier.weight(1f),
                                borderColor = Color.Red,
                                contentColor = Color.Red
                            )
                        }
                    }

                    when {
                        selectedFileUri != null -> {
                            Image(
                                painter = rememberAsyncImagePainter(selectedFileUri),
                                contentDescription = "Selected media",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )
                        }
                        !initialURL.isNullOrEmpty() && !removeMedia -> {
                            AsyncImage(
                                model = initialURL,
                                contentDescription = "Current media",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop,
                                error = painterResource(R.drawable.pattern_bean)
                            )
                        }
                        removeMedia -> {
                            BodyText(text = "Media will be removed.", color = Color.Red)
                        }
                        else -> {
                            // No media and none selected
                        }
                    }

                }

                Spacer(modifier = Modifier.height(20.dp))

                if (submitWithoutTitle) {
                    Text(
                        text = "Title must not be empty",
                        color = Color(0xFFC62828),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFFFEBEE), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SecondaryButton(
                        text = "Cancel",
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    )

                    PrimaryButton(
                        text = if (isSubmitting) "Saving..." else confirmText,
                        onClick = {
                            when {
                                title.isEmpty() -> submitWithoutTitle = true
                                isSubmitting -> {}
                                else -> {
                                    val tmp = if (content.isNullOrEmpty()) null else content
                                    onConfirm(
                                        title,
                                        tmp,
                                        selectedFileUri,
                                        removeMedia)
                                }
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}


@Composable
private fun ModernCouponSectionCard(
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        shadowElevation = 4.dp,
        border = BorderStroke(1.dp, OakOrange.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            content = content
        )
    }
}