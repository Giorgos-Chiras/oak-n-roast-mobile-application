package com.oaknroast.frontend.utils

import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap

fun ByteArray.toImageBitmapOrNull(): ImageBitmap? {
    return try {
        val bitmap = BitmapFactory.decodeByteArray(this, 0, size)
        bitmap?.asImageBitmap()
    } catch (_: Exception) {
        null
    }
}