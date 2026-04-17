package com.oaknroast.frontend.model.AppUpdateDto


data class UpdatePolicyDto(
    val updateAvailable: Boolean,
    val required: Boolean,
    val latestVersionCode: Int,
    val minimumRequiredVersionCode: Int,
    val title: String,
    val message: String,
    val playStoreUrl: String
)



