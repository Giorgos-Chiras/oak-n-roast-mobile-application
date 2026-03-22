package com.oaknroast.frontend.remote

import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

suspend fun <T> safeApiCall(
    apiCall: suspend () -> Response<T>
): Result<T> {
    return try {
        val response = apiCall()

        if (response.isSuccessful) {
            val body = response.body()
            if (body != null) {
                Result.success(body)
            } else {
                Result.failure(Exception("Empty response body"))
            }
        } else {
            val errorMessage = response.errorBody()?.string()
                ?.takeIf { it.isNotBlank() }
                ?: "Request failed: ${response.code()}"

            Result.failure(Exception(errorMessage))
        }
    } catch (e: Exception) {
        Result.failure(e.toAppException())
    }
}

suspend fun safeApiCallUnit(
    apiCall: suspend () -> Response<Unit>
): Result<Unit> {
    return try {
        val response = apiCall()

        if (response.isSuccessful) {
            Result.success(Unit)
        } else {
            val errorMessage = response.errorBody()?.string()
                ?.takeIf { it.isNotBlank() }
                ?: "Request failed: ${response.code()}"

            Result.failure(Exception(errorMessage))
        }
    } catch (e: Exception) {
        Result.failure(e.toAppException())
    }
}

fun Throwable.toAppException(): Exception {
    val message = when (this) {
        is SocketTimeoutException -> "The server took too long to respond."
        is UnknownHostException -> "Could not connect to the server."
        is IOException -> "Network error. Check your internet connection."
        else -> this.message ?: "Something went wrong."
    }

    return Exception(message)
}