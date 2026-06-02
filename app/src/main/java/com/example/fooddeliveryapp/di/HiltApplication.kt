package com.example.fooddeliveryapp.di

import android.app.Application
import android.util.Log
import com.example.fooddeliveryapp.auth.LocalAuthStore
import com.example.fooddeliveryapp.auth.ParseManager
import com.example.fooddeliveryapp.local.AppPrefs
import com.example.fooddeliveryapp.local.FavoritesStore
import com.example.fooddeliveryapp.local.OrderHistoryStore
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class HiltApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        installCrashLogger()
        AppPrefs.init(this)
        FavoritesStore.init(this)
        OrderHistoryStore.init(this)
        LocalAuthStore.init(this)
        ParseManager.initialize(this)
    }

    private fun installCrashLogger() {
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            Log.e(CRASH_TAG, "Uncaught exception on thread: ${thread.name}", throwable)
            defaultHandler?.uncaughtException(thread, throwable)
        }
    }

    companion object {
        private const val CRASH_TAG = "FOODIE_CRASH"
    }
}
