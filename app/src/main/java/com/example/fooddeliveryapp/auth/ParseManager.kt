package com.example.fooddeliveryapp.auth

import android.app.Application
import android.util.Log
import com.example.fooddeliveryapp.R
import com.parse.Parse

object ParseManager {

    private const val TAG = "FoodieParse"

    @Volatile
    var isConfigured: Boolean = false
        private set

    fun initialize(application: Application) {
        val appId = application.getString(R.string.parse_app_id).trim()
        val clientKey = application.getString(R.string.parse_client_key).trim()

        if (appId.isEmpty() || clientKey.isEmpty() ||
            appId.startsWith("YOUR_") || clientKey.startsWith("YOUR_")
        ) {
            Log.w(TAG, "Back4App keys not set — running in guest mode (cart API uses demo user).")
            isConfigured = false
            return
        }

        try {
            Parse.initialize(
                Parse.Configuration.Builder(application)
                    .applicationId(appId)
                    .clientKey(clientKey)
                    .server(application.getString(R.string.parse_server_url))
                    .build()
            )
            isConfigured = true
            Log.i(TAG, "Parse initialized successfully.")
        } catch (e: Exception) {
            isConfigured = false
            Log.e(TAG, "Parse initialization failed.", e)
        }
    }

    fun isReady(): Boolean = isConfigured && runCatching { Parse.getApplicationContext() != null }.getOrDefault(false)
}
