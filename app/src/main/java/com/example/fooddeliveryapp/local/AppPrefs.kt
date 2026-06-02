package com.example.fooddeliveryapp.local

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate

object AppPrefs {

    private const val PREFS = "foodie_app_prefs"
    private const val KEY_ONBOARDING = "onboarding_done"
    private const val KEY_DARK_MODE = "dark_mode"

    private lateinit var ctx: Context

    fun init(context: Context) {
        ctx = context.applicationContext
        applyTheme()
    }

    private fun prefs() = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun isOnboardingDone(): Boolean {
        if (!::ctx.isInitialized) return true
        return prefs().getBoolean(KEY_ONBOARDING, false)
    }

    fun setOnboardingDone() {
        prefs().edit().putBoolean(KEY_ONBOARDING, true).apply()
    }

    fun isDarkMode(): Boolean {
        if (!::ctx.isInitialized) return false
        return prefs().getBoolean(KEY_DARK_MODE, false)
    }

    fun setDarkMode(enabled: Boolean) {
        prefs().edit().putBoolean(KEY_DARK_MODE, enabled).apply()
        applyTheme()
    }

    fun applyTheme() {
        val mode = if (isDarkMode()) {
            AppCompatDelegate.MODE_NIGHT_YES
        } else {
            AppCompatDelegate.MODE_NIGHT_NO
        }
        AppCompatDelegate.setDefaultNightMode(mode)
    }
}
