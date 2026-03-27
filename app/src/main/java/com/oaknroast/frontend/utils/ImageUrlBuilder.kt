package com.oaknroast.frontend.utils


private const val IMAGE_BASE_URL = "http://192.168.10.14:8080"
//private const val IMAGE_BASE_URL = "https://oak-n-roast-mobile-application-production.up.railway.app/"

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