package com.example.fooddeliveryapp.ui.orders

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.fooddeliveryapp.databinding.ActivityOrdersBinding
import com.example.fooddeliveryapp.databinding.ItemOrderHistoryBinding
import com.example.fooddeliveryapp.local.OrderHistoryStore
import com.example.fooddeliveryapp.local.OrderRecord

class OrdersActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityOrdersBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbarOrders.setNavigationOnClickListener { finish() }

        val orders = OrderHistoryStore.getOrders()
        binding.textEmptyOrders.visibility = if (orders.isEmpty()) View.VISIBLE else View.GONE
        binding.rvOrders.layoutManager = LinearLayoutManager(this)
        binding.rvOrders.adapter = OrdersAdapter(orders)
    }

    private class OrdersAdapter(private val orders: List<OrderRecord>) :
        RecyclerView.Adapter<OrdersAdapter.Holder>() {

        inner class Holder(val binding: ItemOrderHistoryBinding) : RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
            val binding = ItemOrderHistoryBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
            return Holder(binding)
        }

        override fun getItemCount() = orders.size

        override fun onBindViewHolder(holder: Holder, position: Int) {
            val order = orders[position]
            holder.binding.textOrderId.text = order.orderId
            holder.binding.textOrderDate.text = OrderHistoryStore.formatDate(order.timestamp)
            holder.binding.textOrderSummary.text = order.summary
            holder.binding.textOrderTotal.text = "₺ ${order.total} · ${order.itemCount} items"
        }
    }
}
