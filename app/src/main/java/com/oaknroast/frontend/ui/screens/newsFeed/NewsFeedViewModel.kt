package com.oaknroast.frontend.ui.screens.newsFeed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oaknroast.frontend.model.NewsFeedDTOs.NewsPostResponse
import com.oaknroast.frontend.repository.NewsFeedRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class NewsFeedViewModel(
    private val repository: NewsFeedRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<NewsFeedUiState>(NewsFeedUiState.Loading)
    val uiState: StateFlow<NewsFeedUiState> = _uiState.asStateFlow()

    init {
        loadNews()
    }

    fun refresh() {
        loadNews()
    }

    private fun loadNews() {
        viewModelScope.launch {
            _uiState.value = NewsFeedUiState.Loading
            val result = repository.getAllNewsFeedPosts()
            result.fold(
                onSuccess = { posts ->
                    _uiState.value = NewsFeedUiState.Success(posts)
                },
                onFailure = { throwable ->
                    _uiState.value = NewsFeedUiState.Error(throwable.message ?: "Unknown error")
                }
            )
        }
    }}

sealed class NewsFeedUiState {
    data object Loading : NewsFeedUiState()
    data class Success(val posts: List<NewsPostResponse>) : NewsFeedUiState()
    data class Error(val message: String) : NewsFeedUiState()
}