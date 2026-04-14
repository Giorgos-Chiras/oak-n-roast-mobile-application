package com.oaknroast.frontend.ui.components.newsFeed

import android.net.Uri
import android.webkit.MimeTypeMap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import com.oaknroast.frontend.R
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TextField
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.TextPrimary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

@Composable
fun EditNewsPostDialog(
    initialTitle: String,
    initialContent: String?,
    initialMediaUrl: String?,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (title: String, content: String?, mediaUri: Uri?, removeMedia: Boolean) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf(initialTitle) }
    var content by remember { mutableStateOf(initialContent ?: "") }
    var selectedFileUri by remember { mutableStateOf<Uri?>(null) }
    var removeMedia by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        selectedFileUri = uri
        removeMedia = false // picking a new file overrides removal intent
    }

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        containerColor = MaterialTheme.colorScheme.background,
        title = { TitleText(text = "Edit News Post") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                TextField(
                    value = title,
                    onValueChange = { title = it },
                    label = "Title",
                    singleLine = true
                )
                TextField(
                    value = content,
                    onValueChange = { content = it },
                    label = "Content",
                    singleLine = false,
                    modifier = Modifier.height(120.dp)
                )
                SubtitleText(text = "Media (optional)", color = TextPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SecondaryButton(
                        text = "Choose Image/GIF",
                        onClick = { launcher.launch("image/*") },
                        modifier = Modifier.weight(1f)
                    )
                    if (!initialMediaUrl.isNullOrEmpty() && !removeMedia) {
                        SecondaryButton(
                            text = "Remove Media",
                            onClick = { removeMedia = true },
                            modifier = Modifier.weight(1f),
                            borderColor = Color.Red,
                            contentColor = Color.Red
                        )
                    }
                }
                // Preview of current or selected media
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
                    !initialMediaUrl.isNullOrEmpty() && !removeMedia -> {
                        AsyncImage(
                            model = initialMediaUrl,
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
        },
        confirmButton = {
            PrimaryButton(
                text = if (isSubmitting) "Saving..." else "Save",
                onClick = {
                    // Pass the selected Uri directly
                    onConfirm(title, content.takeIf { it.isNotBlank() }, selectedFileUri, removeMedia)
                },
                enabled = title.isNotBlank() && !isSubmitting
            )
        },
        dismissButton = {
            SecondaryButton(text = "Cancel", onClick = onDismiss)
        }
    )
}
