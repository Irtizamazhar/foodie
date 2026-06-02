package com.example.fooddeliveryapp.auth

import android.util.Log
import com.parse.ParseUser

object UserSession {

    private const val TAG = "FoodieSession"

    fun isLoggedIn(): Boolean {
        if (ParseManager.isReady()) {
            return try {
                ParseUser.getCurrentUser() != null
            } catch (e: Exception) {
                Log.e(TAG, "isLoggedIn failed", e)
                false
            }
        }
        return LocalAuthStore.isLoggedIn()
    }

    fun cartUsername(): String {
        if (ParseManager.isReady()) {
            return try {
                ParseUser.getCurrentUser()?.username ?: fallbackCartUser()
            } catch (e: Exception) {
                Log.e(TAG, "cartUsername failed", e)
                fallbackCartUser()
            }
        }
        return LocalAuthStore.currentEmail() ?: fallbackCartUser()
    }

    fun displayName(): String {
        if (ParseManager.isReady()) {
            return try {
                val user = ParseUser.getCurrentUser() ?: return LocalAuthStore.currentFullName()
                user.getString("fullName")?.takeIf { it.isNotBlank() }
                    ?: user.username?.substringBefore("@")?.replaceFirstChar { it.uppercase() }
                    ?: "Foodie"
            } catch (e: Exception) {
                Log.e(TAG, "displayName failed", e)
                LocalAuthStore.currentFullName()
            }
        }
        return LocalAuthStore.currentFullName()
    }

    fun avatarLetter(): String {
        return displayName().firstOrNull()?.uppercaseChar()?.toString() ?: "F"
    }

    fun currentEmail(): String? {
        if (ParseManager.isReady()) {
            return try {
                ParseUser.getCurrentUser()?.email ?: ParseUser.getCurrentUser()?.username
            } catch (_: Exception) {
                null
            }
        }
        return LocalAuthStore.currentEmail()
    }

    fun currentPhone(): String {
        if (ParseManager.isReady()) {
            return try {
                ParseUser.getCurrentUser()?.getString("phone").orEmpty()
            } catch (_: Exception) {
                ""
            }
        }
        return LocalAuthStore.currentPhone()
    }

    private fun fallbackCartUser() = "kayaalpkoker"
}
