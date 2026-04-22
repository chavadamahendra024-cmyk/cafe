package com.example.cafeapp.user.home

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cafeapp.admin.OrderAdapter
import com.example.cafeapp.databinding.ActivityUserOrdersBinding
import com.example.cafeapp.model.Order
import com.example.cafeapp.utils.Constants
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class UserOrdersActivity : AppCompatActivity() {
    private lateinit var binding: ActivityUserOrdersBinding
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private lateinit var adapter: OrderAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserOrdersBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        setupRecyclerView()
        fetchUserOrders()
    }

    private fun setupRecyclerView() {
        adapter = OrderAdapter(
            emptyList(),
            onOrderClick = { order ->
                if (order.status == Constants.STATUS_OUT_FOR_DELIVERY) {
                    val intent = Intent(this, OrderTrackingActivity::class.java)
                    intent.putExtra(Constants.EXTRA_ORDER_ID, order.orderId)
                    startActivity(intent)
                } else {
                    Toast.makeText(this, "Order Status: ${order.status}", Toast.LENGTH_SHORT).show()
                }
            },
            onDeleteClick = { order ->
                deleteOrder(order)
            },
            onCancelClick = { order ->
                showCancelConfirmationDialog(order)
            }
        )
        binding.rvUserOrders.layoutManager = LinearLayoutManager(this)
        binding.rvUserOrders.adapter = adapter
    }

    private fun showCancelConfirmationDialog(order: Order) {
        AlertDialog.Builder(this)
            .setTitle("Cancel Order")
            .setMessage("Are you sure you want to cancel this order?")
            .setPositiveButton("Yes") { _, _ ->
                cancelOrder(order)
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun cancelOrder(order: Order) {
        val newStatus = if (order.paymentType == "Online") {
            Constants.STATUS_REFUND_PENDING
        } else {
            Constants.STATUS_CANCELLED
        }

        order.orderId?.let { id ->
            db.collection(Constants.ORDERS_COLLECTION).document(id)
                .update("status", newStatus)
                .addOnSuccessListener {
                    val msg = if (newStatus == Constants.STATUS_REFUND_PENDING) {
                        "Order cancelled. Refund request sent to admin."
                    } else {
                        "Order cancelled successfully."
                    }
                    Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Failed to cancel order", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun deleteOrder(order: Order) {
        order.orderId?.let { id ->
            db.collection(Constants.ORDERS_COLLECTION).document(id)
                .delete()
                .addOnSuccessListener {
                    Toast.makeText(this, "Order record deleted", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Failed to delete order", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun fetchUserOrders() {
        val userId = auth.currentUser?.uid ?: return

        db.collection(Constants.ORDERS_COLLECTION)
            .whereEqualTo("userId", userId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { value, error ->
                if (error != null) {
                    Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                val allOrders = value?.toObjects(Order::class.java) ?: emptyList()
                
                if (allOrders.isEmpty()) {
                    binding.tvNoOrders.visibility = View.VISIBLE
                    binding.rvUserOrders.visibility = View.GONE
                } else {
                    binding.tvNoOrders.visibility = View.GONE
                    binding.rvUserOrders.visibility = View.VISIBLE
                    adapter.updateList(allOrders)
                }
            }
    }
}
