package com.oaknroast.frontend.utils

import retrofit2.Response

fun <T> parseError(response: Response<T>): String {
    return try {
        response.errorBody()?.string() ?: "Unknown error"
    } catch (e: Exception) {
        "Unknown error"
    }
}