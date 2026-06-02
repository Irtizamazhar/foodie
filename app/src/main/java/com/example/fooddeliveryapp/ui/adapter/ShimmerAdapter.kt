package com.example.fooddeliveryapp.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.fooddeliveryapp.R

class ShimmerAdapter(private val count: Int = 6) : RecyclerView.Adapter<ShimmerAdapter.ShimmerHolder>() {

    class ShimmerHolder(view: android.view.View) : RecyclerView.ViewHolder(view)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ShimmerHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_shimmer_card, parent, false)
        return ShimmerHolder(view)
    }

    override fun getItemCount(): Int = count

    override fun onBindViewHolder(holder: ShimmerHolder, position: Int) {}
}
