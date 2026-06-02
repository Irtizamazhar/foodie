package com.example.fooddeliveryapp.auth

import android.content.Context

/**
 * Stores accounts on device when Back4App keys are not configured.
 * Same email + password work for login after signup.
 */
object LocalAuthStore {

    private const val PREFS_NAME = "foodie_local_auth"
    private const val KEY_CURRENT_EMAIL = "current_email"
    private const val KEY_CURRENT_NAME = "current_name"
    private const val KEY_CURRENT_PHONE = "current_phone"

    private lateinit var appContext: Context

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    private fun prefs() = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun normalizeEmail(email: String) = email.trim().lowercase()

    fun register(
        email: String,
        password: String,
        fullName: String,
        phone: String
    ): Result<Unit> {
        val key = normalizeEmail(email)
        if (prefs().contains(userPassKey(key))) {
            return Result.failure(Exception("This email is already registered. Please login."))
        }
        prefs().edit()
            .putString(userPassKey(key), password)
            .putString(userNameKey(key), fullName.trim())
            .putString(userPhoneKey(key), phone.trim())
            .apply()
        setCurrentSession(key, fullName.trim(), phone.trim())
        return Result.success(Unit)
    }

    fun login(email: String, password: String): Result<Unit> {
        val key = normalizeEmail(email)
        val storedPass = prefs().getString(userPassKey(key), null)
            ?: return Result.failure(Exception("No account found. Please sign up first."))
        if (storedPass != password) {
            return Result.failure(Exception("Invalid email or password."))
        }
        val name = prefs().getString(userNameKey(key), "") ?: ""
        val phone = prefs().getString(userPhoneKey(key), "") ?: ""
        setCurrentSession(key, name, phone)
        return Result.success(Unit)
    }

    fun isLoggedIn(): Boolean {
        if (!::appContext.isInitialized) return false
        return !prefs().getString(KEY_CURRENT_EMAIL, null).isNullOrBlank()
    }

    fun logout() {
        if (!::appContext.isInitialized) return
        prefs().edit()
            .remove(KEY_CURRENT_EMAIL)
            .remove(KEY_CURRENT_NAME)
            .remove(KEY_CURRENT_PHONE)
            .apply()
    }

    fun currentEmail(): String? {
        if (!::appContext.isInitialized) return null
        return prefs().getString(KEY_CURRENT_EMAIL, null)
    }

    fun currentFullName(): String {
        if (!::appContext.isInitialized) return "Guest"
        return prefs().getString(KEY_CURRENT_NAME, "Guest")?.takeIf { it.isNotBlank() } ?: "Guest"
    }

    fun currentPhone(): String {
        if (!::appContext.isInitialized) return ""
        return prefs().getString(KEY_CURRENT_PHONE, "").orEmpty()
    }

    fun updateProfile(fullName: String, phone: String): Result<Unit> {
        val email = currentEmail()
            ?: return Result.failure(Exception("Please login to edit your profile."))
        val name = fullName.trim()
        if (name.length < 2) {
            return Result.failure(Exception("Name must be at least 2 characters."))
        }
        prefs().edit()
            .putString(userNameKey(email), name)
            .putString(userPhoneKey(email), phone.trim())
            .putString(KEY_CURRENT_NAME, name)
            .putString(KEY_CURRENT_PHONE, phone.trim())
            .apply()
        return Result.success(Unit)
    }

    private fun setCurrentSession(emailKey: String, fullName: String, phone: String) {
        prefs().edit()
            .putString(KEY_CURRENT_EMAIL, emailKey)
            .putString(KEY_CURRENT_NAME, fullName)
            .putString(KEY_CURRENT_PHONE, phone)
            .apply()
    }

    private fun userPassKey(email: String) = "user_${email}_password"
    private fun userNameKey(email: String) = "user_${email}_full_name"
    private fun userPhoneKey(email: String) = "user_${email}_phone"
}
