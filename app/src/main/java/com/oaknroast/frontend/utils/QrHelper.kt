package com.oaknroast.frontend.utils

import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.google.gson.Gson
import com.oaknroast.frontend.model.CashbackDTOs.response.ScannedQrPayload

object QrParser {
    private val gson = Gson()

    fun parse(rawValue: String): ScannedQrPayload? {
        return try {
            gson.fromJson(rawValue, ScannedQrPayload::class.java)
        } catch (_: Exception) {
            null
        }
    }
}

fun ByteArray.toImageBitmapOrNull(): ImageBitmap? {
    return try {
        val bitmap = BitmapFactory.decodeByteArray(this, 0, size)
        bitmap?.asImageBitmap()
    } catch (_: Exception) {
        null
    }
}