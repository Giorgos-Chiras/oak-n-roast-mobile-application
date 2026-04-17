package com.oaknroast.frontend.repository

import com.oaknroast.frontend.model.AppUpdateDto.AppUpdateInfoUi
import com.oaknroast.frontend.model.AppUpdateDto.UpdateRequirement
import com.oaknroast.frontend.remote.apiservices.AppUpdateApiService


class AppUpdateRepository(
    private val api: AppUpdateApiService
) {
    suspend fun getUpdatePolicy(versionCode: Int): AppUpdateInfoUi? {
        val response = api.getUpdatePolicy(versionCode = versionCode)

        if (!response.updateAvailable) return null

        return AppUpdateInfoUi(
            title = response.title,
            message = response.message,
            requirement = if (response.required) {
                UpdateRequirement.REQUIRED
            } else {
                UpdateRequirement.OPTIONAL
            },
            playStoreUrl = response.playStoreUrl
        )
    }
}