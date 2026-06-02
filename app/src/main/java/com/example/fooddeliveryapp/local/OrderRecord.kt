package com.example.fooddeliveryapp.local

data class OrderRecord(
    val orderId: String,
    val total: Int,
    val itemCount: Int,
    val summary: String,
    val timestamp: Long
)
