package com.example.fooddeliveryapp.ui.orders

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.fooddeliveryapp.MainActivity
import com.example.fooddeliveryapp.databinding.ActivityOrderSuccessBinding

class OrderSuccessActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityOrderSuccessBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val orderId = intent.getStringExtra(EXTRA_ORDER_ID).orEmpty()
        val total = intent.getIntExtra(EXTRA_TOTAL, 0)

        binding.textOrderId.text = getString(com.example.fooddeliveryapp.R.string.order_id_label, orderId)
        binding.textOrderTotal.text = "₺ $total"

        binding.buttonViewOrders.setOnClickListener {
            startActivity(Intent(this, OrdersActivity::class.java))
            finish()
        }
        binding.buttonContinueShopping.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP))
            finish()
        }
    }

    companion object {
        const val EXTRA_ORDER_ID = "extra_order_id"
        const val EXTRA_TOTAL = "extra_total"
    }
}
