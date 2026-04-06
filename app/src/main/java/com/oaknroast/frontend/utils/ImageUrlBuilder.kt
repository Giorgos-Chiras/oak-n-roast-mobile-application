package com.oaknroast.frontend.utils

import android.content.Context
import android.net.Uri
import java.io.File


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

        else -> {
            val normalizedPath = if (path.startsWith("images/")) {
                path
            } else {
                "images/$path"
            }

            "$IMAGE_BASE_URL/$normalizedPath"
        }
    }
}

fun uriToFile(context: Context, uri: Uri): File? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val file = File.createTempFile("menu_item_", ".jpg", context.cacheDir)

        file.outputStream().use { output ->
            inputStream.copyTo(output)
        }

        file
    } catch (e: Exception) {
        null
    }
}