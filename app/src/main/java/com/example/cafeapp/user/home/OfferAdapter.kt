package com.example.cafeapp.user.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.cafeapp.databinding.ItemOfferBinding
import com.example.cafeapp.model.Offer

class OfferAdapter(
    private var offers: List<Offer>,
    private val onOfferClick: (Offer) -> Unit
) : RecyclerView.Adapter<OfferAdapter.OfferViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OfferViewHolder {
        val binding = ItemOfferBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return OfferViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OfferViewHolder, position: Int) {
        val offer = offers[position]
        
        Glide.with(holder.itemView.context)
            .load(offer.imageUrl)
            .centerCrop()
            .into(holder.binding.ivOfferImage)
        
        holder.binding.tvOfferTitle.text = offer.title ?: "Special Offer"
        
        holder.itemView.setOnClickListener { onOfferClick(offer) }
    }

    override fun getItemCount() = offers.size

    fun updateList(newList: List<Offer>) {
        offers = newList // Removed limit as requested: show all offers
        notifyDataSetChanged()
    }

    inner class OfferViewHolder(val binding: ItemOfferBinding) : RecyclerView.ViewHolder(binding.root)
}
