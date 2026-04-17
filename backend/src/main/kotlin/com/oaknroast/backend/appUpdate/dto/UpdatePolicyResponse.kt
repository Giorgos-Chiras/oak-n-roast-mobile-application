package com.oaknroast.backend.appUpdate.dto


data class UpdatePolicyResponse(
    val updateAvailable: Boolean,
    val required: Boolean,
    val latestVersionCode: Int,
    val minimumRequiredVersionCode: Int,
    val title: String,
    val message: String,
    val playStoreUrl: String
)