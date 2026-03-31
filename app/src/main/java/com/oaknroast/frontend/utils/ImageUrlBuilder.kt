package com.oaknroast.frontend.utils


/**
 * Use first URL to test on prod backend (& db)
 * Use second url to test on local backend (& db)
 */

private const val IMAGE_BASE_URL = "https://oak-n-roast-mobile-application-production.up.railway.app"
//private const val IMAGE_BASE_URL = "http://10.0.2.2:8080"


fun buildImageUrl(path: String?): String? {
    if (path.isNullOrBlank()) return null

    return when {
        path.startsWith("http://localhost:8080") ->
            path.replace("http://localhost:8080", IMAGE_BASE_URL)

        path.startsWith("http://127.0.0.1:8080") ->
            path.replace("http://127.0.0.1:8080", IMAGE_BASE_URL)

        path.startsWith("http://") || path.startsWith("https://") ->
            path

        path.endsWith("/") ->
            "$IMAGE_BASE_URL$path"

        else ->
            "$IMAGE_BASE_URL/$path"
    }
}