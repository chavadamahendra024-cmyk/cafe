package com.example.cafeapp.user.cart

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.cafeapp.databinding.ItemCartBinding
import com.example.cafeapp.model.CartItem

class CartAdapter(
    private var cartItems: List<CartItem>,
    private val onQuantityChanged: (CartItem, Int) -> Unit,
    private val onDeleteClicked: (CartItem) -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    class CartViewHolder(val binding: ItemCartBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val binding = ItemCartBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CartViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        val item = cartItems[position]
        holder.binding.tvCartItemName.text = item.itemName
        holder.binding.tvCartItemPrice.text = "₹${item.itemPrice}"
        holder.binding.tvQuantity.text = item.quantity.toString()

        Glide.with(holder.itemView.context)
            .load(item.itemImage)
            .into(holder.binding.ivCartItemImage)

        holder.binding.btnPlus.setOnClickListener {
            onQuantityChanged(item, item.quantity + 1)
        }

        holder.binding.btnMinus.setOnClickListener {
            if (item.quantity > 1) {
                onQuantityChanged(item, item.quantity - 1)
            }
        }

        holder.binding.btnDelete.setOnClickListener {
            onDeleteClicked(item)
        }
    }

    override fun getItemCount() = cartItems.size

    fun updateList(newList: List<CartItem>) {
        cartItems = newList
        notifyDataSetChanged()
    }
}
