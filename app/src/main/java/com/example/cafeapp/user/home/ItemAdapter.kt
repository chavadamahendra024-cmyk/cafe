package com.example.cafeapp.user.home

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.cafeapp.databinding.ItemCafeBinding
import com.example.cafeapp.model.Item
import com.example.cafeapp.model.Offer
import java.util.Locale

class ItemAdapter(
    private var items: List<Item>,
    private val onItemClick: (Item, Int) -> Unit,
    private val onAddToCartClick: (Item, Double) -> Unit
) : RecyclerView.Adapter<ItemAdapter.ItemViewHolder>() {

    private var activeOffers: List<Offer> = emptyList()

    class ItemViewHolder(val binding: ItemCafeBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val binding = ItemCafeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ItemViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
        val item = items[position]
        holder.binding.tvItemName.text = item.name
        
        // Check if there is an active offer for this item
        val offer = activeOffers.find { it.itemIds.contains(item.id) }
        var finalPrice = item.price ?: 0.0
        var discountPercent = 0

        if (offer != null) {
            // Priority 1: offerPrice from Offer model
            // Priority 2: calculate from discountPercentage
            val discountedPrice = if (offer.offerPrice > 0) {
                offer.offerPrice
            } else {
                discountPercent = offer.discountPercentage
                finalPrice - (finalPrice * discountPercent / 100)
            }
            
            // Show only Offer Price
            holder.binding.tvItemPrice.text = String.format(Locale.getDefault(), "Offer Price: ₹%.2f", discountedPrice)
            holder.binding.tvOriginalPrice.visibility = View.GONE
            
            finalPrice = discountedPrice
        } else {
            // Regular Price (Reverts automatically if offer is removed)
            holder.binding.tvItemPrice.text = String.format(Locale.getDefault(), "₹%.2f", finalPrice)
            holder.binding.tvOriginalPrice.visibility = View.GONE
        }
        
        Glide.with(holder.itemView.context)
            .load(item.image)
            .centerCrop()
            .into(holder.binding.ivItemImage)

        val currentFinalPrice = finalPrice
        holder.itemView.setOnClickListener { onItemClick(item, discountPercent) }
        holder.binding.btnAddToCart.setOnClickListener { onAddToCartClick(item, currentFinalPrice) }
    }

    override fun getItemCount() = items.size

    fun updateList(newList: List<Item>) {
        // Deduplicate by name to prevent manual duplicates showing up twice
        items = newList.distinctBy { it.name?.trim()?.lowercase() }
        notifyDataSetChanged()
    }

    fun updateOffers(offers: List<Offer>) {
        activeOffers = offers
        notifyDataSetChanged()
    }
}
