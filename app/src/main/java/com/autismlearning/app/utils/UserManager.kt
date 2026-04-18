package com.autismlearning.app.utils

import android.content.Context
import android.content.SharedPreferences

class UserManager(context: Context) {
    
    private val prefs: SharedPreferences = context.getSharedPreferences("user_data", Context.MODE_PRIVATE)
    
    fun saveUserName(name: String) {
        prefs.edit().putString("user_name", name).apply()
    }
    
    fun getUserName(): String {
        return prefs.getString("user_name", "") ?: ""
    }
    
    fun hasUserName(): Boolean {
        return getUserName().isNotEmpty()
    }
    
    fun getCurrentUser(): String {
        return getUserName()
    }
    
    fun getWelcomeMessage(): String {
        val name = getUserName()
        return if (name.isNotEmpty()) {
            "Welcome back, $name!"
        } else {
            "Welcome to Learning Helper!"
        }
    }
    
    fun clearUserData() {
        prefs.edit().clear().apply()
    }
}