package com.oaknroast.frontend.remote.apiservices



import com.oaknroast.frontend.model.AnalyticsDto.AllAnalyticsDTO
import com.oaknroast.frontend.model.AnalyticsDto.UserAnalyticsDTO
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface AdminAnalyticsApiService {

    @GET("/adminAnalytics/all")
    suspend fun getAllAnalytics(): Response<AllAnalyticsDTO>

    @GET("/adminAnalytics/{userId}")
    suspend fun getUserAnalytics(
        @Path("userId") userId: Long
    ): Response<UserAnalyticsDTO>
}