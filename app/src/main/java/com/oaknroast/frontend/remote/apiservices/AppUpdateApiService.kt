package com.oaknroast.frontend.remote.apiservices

import com.oaknroast.frontend.model.AppUpdateDto.UpdatePolicyDto


import retrofit2.http.GET
import retrofit2.http.Query

interface AppUpdateApiService {

    @GET("/api/app/update-policy")
    suspend fun getUpdatePolicy(
        @Query("platform") platform: String = "android",
        @Query("versionCode") versionCode: Int
    ): UpdatePolicyDto
}