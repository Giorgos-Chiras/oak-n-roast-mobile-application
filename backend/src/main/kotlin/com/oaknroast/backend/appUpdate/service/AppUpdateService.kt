package com.oaknroast.backend.appUpdate.service


import com.oaknroast.backend.appUpdate.dto.UpdatePolicyResponse
import com.oaknroast.backend.appUpdate.model.AndroidUpdateProperties
import org.springframework.stereotype.Service

@Service
class AppUpdateService(
    //Propertiues from application.yaml
    private val properties: AndroidUpdateProperties
) {
    fun getAndroidPolicy(versionCode: Int): UpdatePolicyResponse {
        //Checks whether version is smaller that minimum required
        val isRequired = versionCode < properties.minimumRequiredVersionCode
        //Check if versions is latest
        val isOptional = versionCode < properties.latestVersionCode
        //If there is an optional or required update then there is an update available
        val updateAvailable = isRequired || isOptional

        //Get message
        val message = if (isRequired) {
            "Please update Oak n' Roast app to continue using the app."
        } else {
            properties.message
        }

        //Return the policy for frontend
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