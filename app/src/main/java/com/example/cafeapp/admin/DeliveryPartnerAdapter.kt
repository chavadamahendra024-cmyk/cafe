package com.example.cafeapp.admin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.cafeapp.databinding.ItemDeliveryPartnerBinding
import com.example.cafeapp.model.DeliveryPartner

class DeliveryPartnerAdapter(
    private var partners: List<DeliveryPartner>,
    private val onItemClick: (DeliveryPartner) -> Unit
) : RecyclerView.Adapter<DeliveryPartnerAdapter.PartnerViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PartnerViewHolder {
        val binding = ItemDeliveryPartnerBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PartnerViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PartnerViewHolder, position: Int) {
        holder.bind(partners[position])
    }

    override fun getItemCount(): Int = partners.size

    fun updateList(newList: List<DeliveryPartner>) {
        partners = newList
        notifyDataSetChanged()
    }

    inner class PartnerViewHolder(private val binding: ItemDeliveryPartnerBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(partner: DeliveryPartner) {
            binding.tvPartnerName.text = partner.name
            binding.tvPartnerPhone.text = "Phone: ${partner.phoneNumber}"
            binding.tvVehicleNumber.text = "Vehicle: ${partner.vehicleNumber}"
            binding.tvAvailability.text = if (partner.isAvailable) "Available" else "Not Available"
            binding.tvAvailability.setTextColor(
                if (partner.isAvailable) 
                    binding.root.context.getColor(android.R.color.holo_green_dark)
                else 
                    binding.root.context.getColor(android.R.color.holo_red_dark)
            )
            binding.root.setOnClickListener { onItemClick(partner) }
        }
    }
}