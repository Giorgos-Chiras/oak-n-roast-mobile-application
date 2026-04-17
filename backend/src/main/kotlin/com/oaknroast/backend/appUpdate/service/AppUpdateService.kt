package com.oaknroast.backend.appUpdate.service


import com.oaknroast.backend.appUpdate.dto.UpdatePolicyResponse
import com.oaknroast.backend.appUpdate.model.AndroidUpdateProperties
import org.springframework.stereotype.Service

@Service
class AppUpdateService(
    private val properties: AndroidUpdateProperties
) {
    fun getAndroidPolicy(versionCode: Int): UpdatePolicyResponse {
        val isRequired = versionCode < properties.minimumRequiredVersionCode
        val isOptional = versionCode < properties.latestVersionCode
        val updateAvailable = isRequired || isOptional

        val message = if (isRequired) {
            "Please update Oak n' Roast app to continue using the app."
        } else {
            properties.message
        }

        return UpdatePolicyResponse(
            updateAvailable = updateAvailable,
            required = isRequired,
            latestVersionCode = properties.latestVersionCode,
            minimumRequiredVersionCode = properties.minimumRequiredVersionCode,
            title = properties.title,
            message = message,
            playStoreUrl = properties.playStoreUrl
        )
    }
}