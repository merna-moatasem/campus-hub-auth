
package com.example.campushub

import android.content.Context

class SessionManager(context: Context) {

    private val preferences = context.getSharedPreferences(
        "CampusHubSession",
        Context.MODE_PRIVATE
    )

    fun saveSession(
        token: String,
        name: String,
        email: String,
        role: String
    ) {
        preferences.edit()
            .putString("token", token)
            .putString("name", name)
            .putString("email", email)
            .putString("role", role)
            .apply()
    }
    fun getToken(): String? {
        return preferences.getString("token", null)
    }

    fun getRole(): String? {
        return preferences.getString("role", null)
    }

    fun clearSession() {
        preferences.edit().clear().apply()
    }
}
