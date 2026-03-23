package com.oaknroast.frontend.remote

import android.content.Context
import android.util.Log

class SessionManager(context: Context) {

    private val prefs = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)

    fun saveToken(token: String) {
        prefs.edit().putString("jwt_token", token).apply()
        Log.d("SESSION", "Saved token: $token")
    }

    fun getToken(): String? {
        val token = prefs.getString("jwt_token", null)
        Log.d("SESSION", "Read token: $token")
        return token
    }

    fun clearToken() {
        prefs.edit().remove("jwt_token").apply()
    }
}