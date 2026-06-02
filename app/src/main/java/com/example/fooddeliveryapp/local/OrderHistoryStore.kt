package com.example.fooddeliveryapp.local

import android.content.Context
import com.example.fooddeliveryapp.data.entity.SepetYemekler
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object OrderHistoryStore {

    private const val PREFS = "foodie_orders"
    private const val KEY_ORDERS = "orders_json"
    private val gson = Gson()

    private lateinit var ctx: Context

    fun init(context: Context) {
        ctx = context.applicationContext
    }

    fun saveOrder(items: List<SepetYemekler>, total: Int): OrderRecord {
        val summary = items.joinToString(", ") { "${it.yemek_adi} x${it.yemek_siparis_adet}" }
        val record = OrderRecord(
            orderId = "FD-${System.currentTimeMillis() % 1000000}",
            total = total,
            itemCount = items.sumOf { it.yemek_siparis_adet },
            summary = summary,
            timestamp = System.currentTimeMillis()
        )
        val list = getOrders().toMutableList()
        list.add(0, record)
        prefs().edit().putString(KEY_ORDERS, gson.toJson(list.take(30))).apply()
        return record
    }

    fun getOrders(): List<OrderRecord> {
        if (!::ctx.isInitialized) return emptyList()
        val json = prefs().getString(KEY_ORDERS, null) ?: return emptyList()
        val type = object : TypeToken<List<OrderRecord>>() {}.type
        return runCatching { gson.fromJson<List<OrderRecord>>(json, type) }.getOrDefault(emptyList())
    }

    fun formatDate(timestamp: Long): String {
        return SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(timestamp))
    }

    private fun prefs() = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
