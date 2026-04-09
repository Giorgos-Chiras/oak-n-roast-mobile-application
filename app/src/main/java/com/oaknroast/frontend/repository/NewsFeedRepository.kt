package com.oaknroast.frontend.repository

import com.google.gson.Gson
import com.oaknroast.frontend.model.NewsFeedDTOs.CreateNewsPostDTO
import com.oaknroast.frontend.model.NewsFeedDTOs.EditNewsPostDTO
import com.oaknroast.frontend.model.NewsFeedDTOs.NewsPostResponse
import com.oaknroast.frontend.remote.apiservices.NewsFeedApiService
import com.oaknroast.frontend.remote.safeApiCall
import com.oaknroast.frontend.remote.safeApiCallUnit
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File


class NewsFeedRepository(
    private val api: NewsFeedApiService
) {

    suspend fun getNewsFeedPost(id: Long): Result<NewsPostResponse> =
        safeApiCall { api.getPost(id) }

    suspend fun getAllNewsFeedPosts(): Result<List<NewsPostResponse>> =
        safeApiCall { api.getAllPosts() }

    suspend fun createNewsFeedPost(
        dto: CreateNewsPostDTO,
        file: File? = null
    ): Result<NewsPostResponse> {
        return try {
            val postJson = Gson().toJson(dto)
            val postRequestBody =
                postJson.toRequestBody("application/json".toMediaType())

            val filePart = file?.let {
                val requestFile = it.asRequestBody("image/*".toMediaType())
                MultipartBody.Part.createFormData("file", it.name, requestFile)
            }

            safeApiCall {
                api.createPost(postRequestBody, filePart)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateMenuItem(
        id: Long,
        dto: EditNewsPostDTO,
        file: File? = null
    ): Result<NewsPostResponse> {
        return try {
            val postJson = Gson().toJson(dto)
            val postRequestBody =
                postJson.toRequestBody("application/json".toMediaType())

            val filePart = file?.let {
                val requestFile = it.asRequestBody("image/*".toMediaType())
                MultipartBody.Part.createFormData("file", it.name, requestFile)
            }

            safeApiCall {
                api.editPost(id, postRequestBody, filePart)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteMenuItem(id: Long): Result<Unit> =
        safeApiCallUnit { api.deletePost(id) }

}