package com.example.cafeapp.admin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.cafeapp.databinding.ItemAllItemsBinding
import com.example.cafeapp.model.Item

class AllItemsAdapter(
    private var itemList: List<Item>,
    private val onEditClick: (Item) -> Unit,
    private val onDeleteClick: (Item) -> Unit
) : RecyclerView.Adapter<AllItemsAdapter.ItemViewHolder>() {

    class ItemViewHolder(val binding: ItemAllItemsBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val binding = ItemAllItemsBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ItemViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
        val item = itemList[position]
        holder.binding.tvItemName.text = item.name
        holder.binding.tvItemPrice.text = "₹${item.price}"
        
        Glide.with(holder.itemView.context)
            .load(item.image)
            .into(holder.binding.ivItemImage)

        holder.binding.btnEdit.setOnClickListener { onEditClick(item) }
        holder.binding.btnDelete.setOnClickListener { onDeleteClick(item) }
    }

    override fun getItemCount(): Int = itemList.size

    fun updateList(newList: List<Item>) {
        itemList = newList
        notifyDataSetChanged()
    }
}
