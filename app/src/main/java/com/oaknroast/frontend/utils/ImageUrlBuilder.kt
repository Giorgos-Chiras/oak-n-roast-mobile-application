package com.oaknroast.frontend.utils


//private const val IMAGE_BASE_URL = "http://10.0.2.2:8080/"
//private const val IMAGE_BASE_URL = "https://oak-n-roast-mobile-application-production.up.railway.app/"
private const val IMAGE_BASE_URL = "http://192.168.10.126:8080"



fun buildImageUrl(path: String?): String? {
    if (path.isNullOrBlank()) return null

    return when {
        path.startsWith("http://localhost:8080") ->
            path.replace("http://localhost:8080", IMAGE_BASE_URL)

        path.startsWith("http://127.0.0.1:8080") ->
            path.replace("http://127.0.0.1:8080", IMAGE_BASE_URL)

        path.startsWith("http://") || path.startsWith("https://") ->
            path

        path.startsWith("/") ->
            "$IMAGE_BASE_URL$path"

        else ->
            "$IMAGE_BASE_URL/$path"
    }
}