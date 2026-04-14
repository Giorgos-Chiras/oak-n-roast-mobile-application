package com.oaknroast.frontend.repository

import android.os.Build
import androidx.annotation.RequiresApi
import com.google.gson.Gson
import com.oaknroast.frontend.model.NewsFeedDTOs.CreateNewsPostDTO
import com.oaknroast.frontend.model.NewsFeedDTOs.EditNewsPostDTO
import com.oaknroast.frontend.model.NewsFeedDTOs.NewsPostDTO
import com.oaknroast.frontend.model.NewsFeedDTOs.NewsPostResponse
import com.oaknroast.frontend.remote.apiservices.NewsFeedApiService
import com.oaknroast.frontend.remote.safeApiCall
import com.oaknroast.frontend.remote.safeApiCallUnit
import com.oaknroast.frontend.ui.screens.newsFeed.NewsFeedUiState
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.time.LocalDate
import com.oaknroast.frontend.utils.buildImageUrl

@RequiresApi(Build.VERSION_CODES.O)
class NewsFeedRepository(
    private val api: NewsFeedApiService
) {

    suspend fun getNewsFeedPost(id: Long): Result<NewsPostDTO> {
        val tmp: Result<NewsPostResponse> = safeApiCall { api.getPost(id) }
        tmp.fold(
            onSuccess = { post ->
                val tmp2 = NewsPostDTO(
                    id = post.id,
                    title = post.title,
                    content = post.content,
                    uri = buildImageUrl(post.uri),
                    createdAt = LocalDate.parse(post.publishDate),
                    lastEditedAt = if (post.lastEditDate.isNullOrEmpty()) null else LocalDate.parse(post.lastEditDate)
                )
                return Result.success(tmp2)
            },
            onFailure = { throwable ->
                return Result.failure(throwable)
            }
        )
    }

    suspend fun getAllNewsFeedPosts(): Result<List<NewsPostDTO>> {
        val tmp: Result<List<NewsPostResponse>> = safeApiCall { api.getAllPosts() }
        tmp.fold(
            onSuccess = { posts ->
                val tempList = mutableListOf<NewsPostDTO>()
                var tmp2: NewsPostDTO
                for (post in posts) {
                    tmp2 = NewsPostDTO(
                        id = post.id,
                        title = post.title,
                        content = post.content,
                        uri = buildImageUrl(post.uri),
                        createdAt = LocalDate.parse(post.publishDate),
                        lastEditedAt = if (post.lastEditDate.isNullOrEmpty()) null else LocalDate.parse(post.lastEditDate)
                    )
                    tempList.add(tmp2)
                }
                return Result.success(tempList)
            },
            onFailure = { throwable ->
                return Result.failure(throwable)
            }
        )

    }

    suspend fun createNewsFeedPost(
        dto: CreateNewsPostDTO,
        file: File? = null
    ): Result<NewsPostDTO> {
        return try {
            val postJson = Gson().toJson(dto)
            val postRequestBody =
                postJson.toRequestBody("application/json".toMediaType())

            val filePart = file?.let {
                val requestFile = it.asRequestBody("image/*".toMediaType())
                MultipartBody.Part.createFormData("file", it.name, requestFile)
            }

            val tmp: Result<NewsPostResponse> = safeApiCall {
                api.createPost(postRequestBody, filePart)
            }
            tmp.fold(
                onSuccess = { post ->
                    val tmp2 = NewsPostDTO(
                        id = post.id,
                        title = post.title,
                        content = post.content,
                        uri = buildImageUrl(post.uri),
                        createdAt = LocalDate.parse(post.publishDate),
                        lastEditedAt = if (post.lastEditDate.isNullOrEmpty()) null else LocalDate.parse(post.lastEditDate)
                    )
                    return Result.success(tmp2)
                },
                onFailure = { throwable ->
                    return Result.failure(throwable)
                }
            )

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun editNewsFeedPost(
        id: Long,
        dto: EditNewsPostDTO,
        file: File? = null
    ): Result<NewsPostDTO> {
        return try {
            val postJson = Gson().toJson(dto)
            val postRequestBody =
                postJson.toRequestBody("application/json".toMediaType())

            val filePart = file?.let {
                val requestFile = it.asRequestBody("image/*".toMediaType())
                MultipartBody.Part.createFormData("file", it.name, requestFile)
            }

            val tmp: Result<NewsPostResponse> = safeApiCall {
                api.editPost(id, postRequestBody, filePart)
            }
            tmp.fold(
                onSuccess = { post ->
                    val tmp2 = NewsPostDTO(
                        id = post.id,
                        title = post.title,
                        content = post.content,
                        uri = buildImageUrl(post.uri),
                        createdAt = LocalDate.parse(post.publishDate),
                        lastEditedAt = if (post.lastEditDate.isNullOrEmpty()) null else LocalDate.parse(post.lastEditDate)
                    )
                    return Result.success(tmp2)
                },
                onFailure = { throwable ->
                    return Result.failure(throwable)
                }
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteNewsFeedPost(id: Long): Result<Unit> =
        safeApiCallUnit { api.deletePost(id) }

}