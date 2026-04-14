package com.oaknroast.frontend.remote.apiservices


import com.oaknroast.frontend.model.NewsFeedDTOs.CreateNewsPostDTO
import com.oaknroast.frontend.model.NewsFeedDTOs.EditNewsPostDTO
import com.oaknroast.frontend.model.NewsFeedDTOs.NewsPostResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path

interface NewsFeedApiService {

    @GET("/newsFeed/{id}")
    suspend fun getPost(
        @Path("id") id: Long
    ): Response<NewsPostResponse>

    @GET("/newsFeed/all")
    suspend fun getAllPosts(
    ): Response<List<NewsPostResponse>>

    @Multipart
    @POST("/newsFeed")
    suspend fun createPost( // Admin only
        @Part("newsPost") createPostDto: RequestBody,
        @Part file: MultipartBody.Part? = null
    ): Response<NewsPostResponse>

    @Multipart
    @PUT("/newsFeed/{id}")
    suspend fun editPost( // Admin only
        @Path("id") id: Long,
        @Part("edits") editPostDto: RequestBody,
        @Part file: MultipartBody.Part? = null
    ): Response<NewsPostResponse>

    @DELETE("/newsFeed/{id}")
    suspend fun deletePost( // Admin only
        @Path("id") id: Long
    ): Response<Unit>

}