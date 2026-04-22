package com.example.cafeapp.user.bill

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.cafeapp.databinding.ItemBillBinding
import com.example.cafeapp.model.CartItem

class BillItemsAdapter(private val items: List<CartItem>) : 
    RecyclerView.Adapter<BillItemsAdapter.BillViewHolder>() {

    class BillViewHolder(val binding: ItemBillBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BillViewHolder {
        val binding = ItemBillBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BillViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BillViewHolder, position: Int) {
        val item = items[position]
        holder.binding.tvItemName.text = item.itemName
        holder.binding.tvItemQty.text = "x ${item.quantity}"
        holder.binding.tvItemPrice.text = "₹${String.format("%.2f", (item.itemPrice ?: 0.0) * item.quantity)}"
    }

    override fun getItemCount() = items.size
}
