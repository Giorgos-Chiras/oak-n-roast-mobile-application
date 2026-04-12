package com.oaknroast.frontend.repository

import com.oaknroast.frontend.model.AnalyticsDto.AllAnalyticsDTO
import com.oaknroast.frontend.model.AnalyticsDto.UserAnalyticsDTO
import com.oaknroast.frontend.remote.apiservices.AdminAnalyticsApiService
import com.oaknroast.frontend.remote.safeApiCall


class AdminAnalyticsRepository(
    private val apiService: AdminAnalyticsApiService
) {

    suspend fun getAllAnalytics(): Result<AllAnalyticsDTO> {
        return safeApiCall {
            apiService.getAllAnalytics()
        }
    }

    suspend fun getUserAnalytics(userId: Long): Result<UserAnalyticsDTO> {
        return safeApiCall {
            apiService.getUserAnalytics(userId)
        }
    }
}