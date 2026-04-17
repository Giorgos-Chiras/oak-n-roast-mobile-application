package com.oaknroast.backend.appUpdate.model

import org.springframework.boot.context.properties.ConfigurationProperties



@ConfigurationProperties(prefix = "app.update.android")
data class AndroidUpdateProperties(
    var latestVersionCode: Int = 1,
    var minimumRequiredVersionCode: Int = 1,
    var title: String = "Update available",
    var message: String = "A new version of the app is available.",
    var playStoreUrl: String = ""
)