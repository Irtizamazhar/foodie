package com.example.fooddeliveryapp.local

import android.content.Context

object FavoritesStore {

    private const val PREFS = "foodie_favorites"
    private const val KEY_IDS = "favorite_ids"

    private lateinit var ctx: Context

    fun init(context: Context) {
        ctx = context.applicationContext
    }

    private fun prefs() = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun isFavorite(yemekId: Int): Boolean {
        if (!::ctx.isInitialized) return false
        return prefs().getStringSet(KEY_IDS, emptySet())?.contains(yemekId.toString()) == true
    }

    fun toggle(yemekId: Int): Boolean {
        val set = prefs().getStringSet(KEY_IDS, emptySet())?.toMutableSet() ?: mutableSetOf()
        val key = yemekId.toString()
        val added = if (set.contains(key)) {
            set.remove(key)
            false
        } else {
            set.add(key)
            true
        }
        prefs().edit().putStringSet(KEY_IDS, set).apply()
        return added
    }
}
