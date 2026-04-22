package com.example.cafeapp.partner

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cafeapp.admin.DeliveryTrackingActivity
import com.example.cafeapp.admin.OrderAdapter
import com.example.cafeapp.databinding.ActivityPartnerDashboardBinding
import com.example.cafeapp.model.Order
import com.example.cafeapp.utils.Constants
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class PartnerDashboardActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPartnerDashboardBinding
    private lateinit var adapter: OrderAdapter
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPartnerDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        fetchAssignedOrders()
    }

    private fun setupRecyclerView() {
        adapter = OrderAdapter(emptyList(), { order ->
            val intent = Intent(this, DeliveryTrackingActivity::class.java)
            intent.putExtra(Constants.EXTRA_ORDER_ID, order.orderId)
            startActivity(intent)
        })
        binding.rvAssignedOrders.layoutManager = LinearLayoutManager(this)
        binding.rvAssignedOrders.adapter = adapter
    }

    private fun fetchAssignedOrders() {
        val partnerId = auth.currentUser?.uid ?: return

        db.collection(Constants.ORDERS_COLLECTION)
            .whereEqualTo("deliveryPartnerId", partnerId)
            .whereEqualTo("status", Constants.STATUS_OUT_FOR_DELIVERY)
            .addSnapshotListener { value, error ->
                if (error != null) {
                    Toast.makeText(this, "Error fetching orders", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                val orders = value?.toObjects(Order::class.java) ?: emptyList()
                adapter.updateList(orders)

                if (orders.isEmpty()) {
                    binding.tvNoOrders.visibility = View.VISIBLE
                } else {
                    binding.tvNoOrders.visibility = View.GONE
                }
            }
    }
}