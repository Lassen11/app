package com.example.mobileapp.utils

import android.content.Context
import android.content.SharedPreferences
import com.example.mobileapp.User

object UserManager {
    private const val PREFS_NAME = "user_session"
    private const val KEY_USER_ID = "user_id"
    private const val KEY_USER_NAME = "user_name"
    private const val KEY_USER_EMAIL = "user_email"
    private const val KEY_IS_GUEST = "is_guest"

    fun saveUser(context: Context, user: User) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().apply {
            putString(KEY_USER_ID, user.id)
            putString(KEY_USER_NAME, user.name)
            putString(KEY_USER_EMAIL, user.email)
            putBoolean(KEY_IS_GUEST, user.isGuest)
            apply()
        }
    }

    fun getCurrentUser(context: Context): User? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val id = prefs.getString(KEY_USER_ID, null) ?: return null
        val name = prefs.getString(KEY_USER_NAME, "") ?: ""
        val email = prefs.getString(KEY_USER_EMAIL, "") ?: ""
        val isGuest = prefs.getBoolean(KEY_IS_GUEST, false)
        
        return User(id, name, email, isGuest)
    }

    fun isLoggedIn(context: Context): Boolean {
        return getCurrentUser(context) != null
    }

    fun isGuest(context: Context): Boolean {
        return getCurrentUser(context)?.isGuest == true
    }

    fun logout(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().clear().apply()
    }

    fun getUserDisplayName(context: Context): String {
        val user = getCurrentUser(context)
        return when {
            user == null -> "Пользователь"
            user.isGuest -> "Гость"
            else -> user.name
        }
    }
}
