package com.oaknroast.frontend.model.AppUpdateDto


enum class UpdateRequirement {
    OPTIONAL,
    REQUIRED
}

data class AppUpdateInfoUi(
    val title: String,
    val message: String,
    val requirement: UpdateRequirement,
    val playStoreUrl: String
)