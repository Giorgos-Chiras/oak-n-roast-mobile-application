package com.oaknroast.frontend.ui.components.newsFeed


import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import com.oaknroast.frontend.ui.theme.TextSecondary

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun NewsPostEditorDialog(
    dialogTitle: String,
    confirmText: String,
    initialTitle: String,
    initialContent: String?,
    initialURL: String?,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (
        title: String,
        context: String?,
        uri: Uri?,
        removeMedia: Boolean
    ) -> Unit
) {
    var title by remember(initialTitle) { mutableStateOf(initialTitle) }
    var content by remember(initialContent) { mutableStateOf(initialContent) }
    var selectedFileUri by remember { mutableStateOf<Uri?>(null) }
    var removeMedia by remember(initialURL) { mutableStateOf(false) }
    var submitWithoutTitle by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        selectedFileUri = uri
        if (uri != null) {
            removeMedia = false
        }
    }

    Dialog(
        onDismissRequest = {
            if (!isSubmitting) onDismiss()
        }
    ) {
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
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        TitleText(text = dialogTitle)
                        Spacer(modifier = Modifier.height(4.dp))
                        SubtitleText(
                            text = if (dialogTitle.contains("Edit", ignoreCase = true)) {
                                "Edit news post"
                            } else {
                                "Create news post"
                            },
                            color = TextSecondary
                        )
                    }

                    IconButton(
                        onClick = { if (!isSubmitting) onDismiss() }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = OakOrange
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                NewsFeedModernPopup {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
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
                            onValueChange = { content = it },
                            label = "Message (optional)",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SubtitleText(
                            text = "Media (optional)",
                            color = TextPrimary
                        )

                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            SecondaryButton(
                                text = "Choose Image/GIF",
                                onClick = { launcher.launch("image/*") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            if (selectedFileUri != null || (!initialURL.isNullOrEmpty() && !removeMedia)) {
                                SecondaryButton(
                                    text = "Remove Media",
                                    onClick = {
                                        removeMedia = true
                                        selectedFileUri = null
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    borderColor = Color.Red,
                                    contentColor = Color.Red
                                )
                            }
                        }

                        when {
                            selectedFileUri != null -> {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                ) {
                                    Image(
                                        painter = rememberAsyncImagePainter(selectedFileUri),
                                        contentDescription = "Selected media",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(180.dp)
                                            .clip(RoundedCornerShape(18.dp)),
                                        contentScale = ContentScale.Fit
                                    )
                                }
                            }

                            !initialURL.isNullOrEmpty() && !removeMedia -> {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                ) {
                                    AsyncImage(
                                        model = initialURL,
                                        contentDescription = "Current media",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(180.dp)
                                            .clip(RoundedCornerShape(18.dp)),
                                        contentScale = ContentScale.Fit,
                                        error = painterResource(R.drawable.pattern_bean)
                                    )
                                }
                            }

                            removeMedia -> {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color(0xFFFFEBEE),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    BodyText(
                                        text = "Media will be removed when you save this post.",
                                        color = Color(0xFFD32F2F),
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                if (submitWithoutTitle) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFFFEBEE)
                    ) {
                        Text(
                            text = "Title must not be empty",
                            color = Color(0xFFC62828),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SecondaryButton(
                        text = "Cancel",
                        onClick = {
                            if (!isSubmitting) onDismiss()
                        },
                        modifier = Modifier.weight(1f)
                    )

                    PrimaryButton(
                        text = if (isSubmitting) "Saving..." else confirmText,
                        onClick = {
                            when {
                                isSubmitting -> Unit
                                title.trim().isEmpty() -> submitWithoutTitle = true
                                else -> {
                                    val updatedContent = content?.takeIf { it.isNotBlank() }
                                    onConfirm(
                                        title.trim(),
                                        updatedContent,
                                        selectedFileUri,
                                        removeMedia
                                    )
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