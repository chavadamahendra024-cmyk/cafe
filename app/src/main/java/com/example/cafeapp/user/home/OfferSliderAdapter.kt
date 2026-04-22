package com.example.cafeapp.user.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.cafeapp.databinding.ItemOfferBinding
import com.example.cafeapp.model.Offer
import java.util.Locale

class OfferSliderAdapter(
    private var offers: List<Offer>,
    private val onOfferClick: (Offer) -> Unit
) : RecyclerView.Adapter<OfferSliderAdapter.OfferViewHolder>() {

    class OfferViewHolder(val binding: ItemOfferBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OfferViewHolder {
        val binding = ItemOfferBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return OfferViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OfferViewHolder, position: Int) {
        val offer = offers[position]
        
        // Professional Image Loading
        Glide.with(holder.itemView.context)
            .load(offer.imageUrl)
            .centerCrop()
            .into(holder.binding.ivOfferImage)
        
        // Dynamic Title
        holder.binding.tvOfferTitle.text = offer.title ?: "Special Offer"
        
        // Offer Price Badge
        if (offer.offerPrice > 0) {
            holder.binding.tvOfferPriceLabel.text = String.format(Locale.getDefault(), "Offer Price: ₹%.2f", offer.offerPrice)
            holder.binding.tvOfferPriceLabel.visibility = android.view.View.VISIBLE
        } else {
            holder.binding.tvOfferPriceLabel.visibility = android.view.View.GONE
        }

        holder.itemView.setOnClickListener { onOfferClick(offer) }
    }

    override fun getItemCount() = offers.size

    fun updateList(newList: List<Offer>) {
        offers = newList
        notifyDataSetChanged()
    }
}
