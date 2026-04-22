package com.example.cafeapp.admin

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.cafeapp.databinding.ItemOrderBinding
import com.example.cafeapp.model.Order
import com.example.cafeapp.utils.Constants
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OrderAdapter(
    private var orders: List<Order>,
    private val onOrderClick: (Order) -> Unit,
    private val onDeleteClick: ((Order) -> Unit)? = null,
    private val onCancelClick: ((Order) -> Unit)? = null
) : RecyclerView.Adapter<OrderAdapter.OrderViewHolder>() {

    class OrderViewHolder(val binding: ItemOrderBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val binding = ItemOrderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return OrderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val order = orders[position]
        holder.binding.tvOrderId.text = "Order #${order.orderId?.takeLast(5)}"
        holder.binding.tvUserName.text = "User: ${order.userName}"
        holder.binding.tvTotalPrice.text = "Total: ₹${String.format("%.2f", order.totalPrice)}"
        
        val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
        holder.binding.tvOrderDate.text = "Date: ${sdf.format(Date(order.timestamp ?: 0))}"

        // Set Order Type and Table Number visibility
        holder.binding.tvOrderType.text = order.orderType.uppercase(Locale.getDefault())
        if (order.orderType == "Dine-in") {
            holder.binding.tvTableNumber.visibility = View.VISIBLE
            holder.binding.tvTableNumber.text = "Table: ${order.tableNumber ?: "N/A"}"
            holder.binding.tvOrderType.setBackgroundColor(Color.parseColor("#F3E5F5"))
            holder.binding.tvOrderType.setTextColor(Color.parseColor("#7B1FA2"))
        } else if (order.orderType == "Home Delivery") {
            holder.binding.tvTableNumber.visibility = View.GONE
            holder.binding.tvOrderType.setBackgroundColor(Color.parseColor("#E1F5FE"))
            holder.binding.tvOrderType.setTextColor(Color.parseColor("#0288D1"))
        } else {
            holder.binding.tvTableNumber.visibility = View.GONE
            holder.binding.tvOrderType.setBackgroundColor(Color.parseColor("#FFF3E0"))
            holder.binding.tvOrderType.setTextColor(Color.parseColor("#F57C00"))
        }

        // Status display with color coding
        holder.binding.tvOrderStatus.text = order.status
        when (order.status) {
            Constants.STATUS_CANCELLED -> holder.binding.tvOrderStatus.setTextColor(Color.RED)
            Constants.STATUS_REFUND_PENDING -> holder.binding.tvOrderStatus.setTextColor(Color.parseColor("#FF9800"))
            Constants.STATUS_REFUNDED -> holder.binding.tvOrderStatus.setTextColor(Color.parseColor("#4CAF50"))
            Constants.STATUS_DELIVERED, Constants.STATUS_SERVED -> holder.binding.tvOrderStatus.setTextColor(Color.parseColor("#2E7D32"))
            else -> holder.binding.tvOrderStatus.setTextColor(Color.parseColor("#D32F2F"))
        }

        // Show Payment Method info
        val paymentInfo = "Paid via: ${order.paymentType ?: "COD"}"
        holder.binding.tvOrderStatus.append("\n($paymentInfo)")

        // Delete button logic (Admin side usually)
        if (onDeleteClick != null && (order.status == Constants.STATUS_SERVED || order.status == Constants.STATUS_DELIVERED || order.status == Constants.STATUS_CANCELLED || order.status == Constants.STATUS_REFUNDED)) {
            holder.binding.btnDeleteOrder.visibility = View.VISIBLE
            holder.binding.btnDeleteOrder.setOnClickListener { onDeleteClick.invoke(order) }
        } else {
            holder.binding.btnDeleteOrder.visibility = View.GONE
        }

        // Cancel button logic (User side)
        // Can ONLY cancel if status is Not Served AND it is a Home Delivery order
        if (onCancelClick != null && order.status == Constants.STATUS_NOT_SERVED && order.orderType == "Home Delivery") {
            holder.binding.btnCancelOrder.visibility = View.VISIBLE
            holder.binding.btnCancelOrder.setOnClickListener { onCancelClick.invoke(order) }
        } else {
            holder.binding.btnCancelOrder.visibility = View.GONE
        }

        holder.itemView.setOnClickListener { onOrderClick(order) }
    }

    override fun getItemCount() = orders.size

    fun updateList(newList: List<Order>) {
        orders = newList
        notifyDataSetChanged()
    }
}
