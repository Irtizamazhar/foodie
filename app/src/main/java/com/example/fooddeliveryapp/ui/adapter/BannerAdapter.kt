package com.example.fooddeliveryapp.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.example.fooddeliveryapp.R
import com.example.fooddeliveryapp.databinding.ItemBannerBinding

data class BannerItem(
    val imageUrl: String,
    val title: String
)

class BannerAdapter(
    private val items: List<BannerItem>
) : RecyclerView.Adapter<BannerAdapter.BannerHolder>() {

    inner class BannerHolder(val binding: ItemBannerBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BannerHolder {
        val binding = ItemBannerBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BannerHolder(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: BannerHolder, position: Int) {
        val item = items[position]
        holder.binding.textBannerTitle.text = item.title
        Glide.with(holder.itemView.context)
            .load(item.imageUrl)
            .transition(DrawableTransitionOptions.withCrossFade())
            .centerCrop()
            .placeholder(R.color.shimmerBase)
            .error(R.color.accentOrange)
            .into(holder.binding.imageBanner)
    }
}
