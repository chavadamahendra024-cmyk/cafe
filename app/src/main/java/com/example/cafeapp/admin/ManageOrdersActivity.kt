package com.example.cafeapp.admin

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cafeapp.R
import com.example.cafeapp.databinding.ActivityManageOrdersBinding
import com.example.cafeapp.model.Order
import com.example.cafeapp.utils.Constants
import com.example.cafeapp.utils.ThemeHelper
import com.google.android.material.chip.Chip
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class ManageOrdersActivity : AppCompatActivity() {
    private lateinit var binding: ActivityManageOrdersBinding
    private lateinit var adapter: OrderAdapter
    private val db = FirebaseFirestore.getInstance()
    private var allOrders = listOf<Order>()
    private var initialFilter: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeHelper.applyTheme(this)
        super.onCreate(savedInstanceState)
        binding = ActivityManageOrdersBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        initialFilter = intent.getStringExtra("filter_status")

        setupRecyclerView()
        setupFilters()
        fetchOrders()
    }

    private fun setupFilters() {
        binding.filterChipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            val checkedId = checkedIds.firstOrNull()
            if (checkedId != null) {
                val chip = group.findViewById<Chip>(checkedId)
                filterOrders(chip.text.toString())
            }
        }
        
        // Handle initial filter if coming from dashboard
        when (initialFilter) {
            Constants.STATUS_REFUND_PENDING -> binding.chipRefundPending.isChecked = true
            Constants.STATUS_REFUNDED -> binding.chipRefunded.isChecked = true
            Constants.STATUS_CANCELLED -> binding.chipCancelled.isChecked = true
        }
    }

    private fun filterOrders(status: String) {
        val filteredList = if (status == "All") {
            allOrders
        } else {
            allOrders.filter { it.status == status }
        }
        
        adapter.updateList(filteredList)
        
        if (filteredList.isEmpty()) {
            binding.tvNoOrders.visibility = View.VISIBLE
            binding.rvOrders.visibility = View.GONE
            binding.tvNoOrders.text = "No $status orders found"
        } else {
            binding.tvNoOrders.visibility = View.GONE
            binding.rvOrders.visibility = View.VISIBLE
        }
    }

    private fun setupRecyclerView() {
        adapter = OrderAdapter(
            orders = emptyList(),
            onOrderClick = { order ->
                val intent = Intent(this, OrderDetailActivity::class.java)
                intent.putExtra(Constants.EXTRA_ORDER_ID, order.orderId)
                startActivity(intent)
            },
            onDeleteClick = { order ->
                deleteOrder(order)
            }
        )
        binding.rvOrders.layoutManager = LinearLayoutManager(this)
        binding.rvOrders.adapter = adapter
    }

    private fun deleteOrder(order: Order) {
        order.orderId?.let { id ->
            db.collection(Constants.ORDERS_COLLECTION).document(id)
                .delete()
                .addOnSuccessListener {
                    Toast.makeText(this, "Order record removed", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Failed to delete record", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun fetchOrders() {
        db.collection(Constants.ORDERS_COLLECTION)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { value, error ->
                if (error != null) {
                    Toast.makeText(this, "Error fetching orders", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }
                allOrders = value?.toObjects(Order::class.java) ?: emptyList()
                
                val checkedId = binding.filterChipGroup.checkedChipId
                if (checkedId != -1) {
                    val chip = findViewById<Chip>(checkedId)
                    filterOrders(chip.text.toString())
                } else {
                    filterOrders("All")
                }
            }
    }
}
