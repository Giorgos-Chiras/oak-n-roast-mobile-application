package com.oaknroast.frontend.ui.screens.newsFeed

import android.content.Context
import android.net.Uri
import android.os.Build
import android.webkit.MimeTypeMap
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oaknroast.frontend.model.NewsFeedDTOs.CreateNewsPostDTO
import com.oaknroast.frontend.model.NewsFeedDTOs.EditNewsPostDTO
import com.oaknroast.frontend.model.NewsFeedDTOs.NewsPostDTO
import com.oaknroast.frontend.repository.NewsFeedRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.delay

class NewsFeedViewModel(
    private val repository: NewsFeedRepository,
    private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow<NewsFeedUiState>(NewsFeedUiState.Loading)
    val uiState: StateFlow<NewsFeedUiState> = _uiState.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private var hasLoadedOnce = false

    fun ensureLoaded() {
        if (!hasLoadedOnce) {
            hasLoadedOnce = true
            loadNews()
        }
    }


    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    fun refresh() {
        loadNews(isRefresh = true)
    }

    private fun loadNews(isRefresh: Boolean = false) {
        viewModelScope.launch {
            if (isRefresh) {
                _isRefreshing.value = true
            } else {
                _uiState.value = NewsFeedUiState.Loading
            }

            val result = repository.getAllNewsFeedPosts()
            result.fold(
                onSuccess = { posts ->
                    _uiState.value = NewsFeedUiState.Success(posts)
                },
                onFailure = { throwable ->
                    _uiState.value = NewsFeedUiState.Error(
                        throwable.message ?: "Unknown error"
                    )
                }
            )

            if (isRefresh) {
                delay(700)
                _isRefreshing.value = false
            }
        }
    }


    @RequiresApi(Build.VERSION_CODES.O)
    fun editPost(
        id: Long,
        title: String?,
        content: String?,
        mediaUri: Uri?,
        removeMedia: Boolean
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val mediaFile = mediaUri?.let { uri -> uriToFile(context, uri) }
            val dto = EditNewsPostDTO(
                title = title,
                content = content,
                removeUri = removeMedia
            )

            val result = repository.editNewsFeedPost(id, dto, mediaFile)
            result.fold(
                onSuccess = { updatedPost ->
                    _uiState.update { currentState ->
                        if (currentState is NewsFeedUiState.Success) {
                            val updatedList = currentState.posts.map {
                                if (it.id == id) updatedPost else it
                            }
                            NewsFeedUiState.Success(updatedList)
                        } else currentState
                    }
                    _successMessage.value = "Edited successfully"
                },
                onFailure = { throwable ->
                    _uiState.value = NewsFeedUiState.Error(
                        throwable.message ?: "Unknown error"
                    )
                }
            )
            _isSubmitting.value = false
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun deletePost(id: Long) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.deleteNewsFeedPost(id)
            result.fold(
                onSuccess = {
                    _uiState.update { currentState ->
                        if (currentState is NewsFeedUiState.Success) {
                            val updatedList = currentState.posts.filter { it.id != id }
                            NewsFeedUiState.Success(updatedList)
                        } else currentState
                    }
                    _successMessage.value = "Deleted successfully"
                },
                onFailure = { throwable ->
                    _uiState.value = NewsFeedUiState.Error(
                        throwable.message ?: "Unknown error"
                    )
                }
            )
            _isSubmitting.value = false
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun createPost(
        title: String,
        content: String?,
        mediaUri: Uri?
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val mediaFile = mediaUri?.let { uri -> uriToFile(context, uri) }
            val dto = CreateNewsPostDTO(
                title = title,
                content = content
            )

            val result = repository.createNewsFeedPost(dto, mediaFile)
            result.fold(
                onSuccess = { newPost ->
                    _uiState.update { currentState ->
                        if (currentState is NewsFeedUiState.Success) {
                            val updatedList = listOf(newPost) + currentState.posts
                            NewsFeedUiState.Success(updatedList)
                        } else {
                            NewsFeedUiState.Success(listOf(newPost))
                        }
                    }
                    _successMessage.value = "Created successfully"
                },
                onFailure = { throwable ->
                    _uiState.value = NewsFeedUiState.Error(
                        throwable.message ?: "Unknown error"
                    )
                }
            )
            _isSubmitting.value = false
        }
    }

    fun clearMessages() {
        viewModelScope.launch {
            _successMessage.value = null
            _errorMessage.value = null
        }
    }
}


sealed class NewsFeedUiState {
    data object Loading : NewsFeedUiState()
    data class Success(val posts: List<NewsPostDTO>) : NewsFeedUiState()
    data class Error(val message: String) : NewsFeedUiState()
}

/**
 * Converts a content:// or file:// Uri to a temporary File that can be uploaded.
 * The file is copied to the app's cache directory and will be deleted automatically when space is needed.
 */
private suspend fun uriToFile(context: Context, uri: Uri): File? {
    return withContext(Dispatchers.IO) {
        try {
            val contentResolver = context.contentResolver
            val mimeType = contentResolver.getType(uri) ?: "image/*"
            val extension = MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType) ?: "tmp"
            val tempFile = File(context.cacheDir, "upload_${System.currentTimeMillis()}.$extension")

            contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(tempFile).use { output ->
                    input.copyTo(output)
                }
            }
            tempFile
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}