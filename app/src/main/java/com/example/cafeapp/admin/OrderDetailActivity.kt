package com.example.cafeapp.admin

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.cafeapp.databinding.ActivityOrderDetailBinding
import com.example.cafeapp.model.Order
import com.example.cafeapp.utils.Constants
import com.example.cafeapp.utils.LocationService
import com.google.firebase.firestore.FirebaseFirestore

class OrderDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityOrderDetailBinding
    private val db = FirebaseFirestore.getInstance()
    private var orderId: String? = null
    private var isSharingLocation = false
    private var currentOrder: Order? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrderDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        orderId = intent.getStringExtra(Constants.EXTRA_ORDER_ID)

        if (orderId != null) {
            fetchOrderDetails(orderId!!)
        }

        binding.btnOutForDelivery.setOnClickListener { 
            updateStatus(Constants.STATUS_OUT_FOR_DELIVERY)
        }
        binding.btnServed.setOnClickListener { updateStatus(Constants.STATUS_SERVED) }
        binding.btnNotServed.setOnClickListener { updateStatus(Constants.STATUS_NOT_SERVED) }
        
        binding.btnMarkRefunded.setOnClickListener {
            showRefundConfirmationDialog()
        }

        binding.btnViewLocation.setOnClickListener {
            viewDeliveryLocation()
        }

        binding.btnShareLocation.setOnClickListener {
            if (isSharingLocation) {
                stopLocationService()
            } else {
                startLocationService()
            }
        }
    }

    private fun showRefundConfirmationDialog() {
        AlertDialog.Builder(this)
            .setTitle("Confirm Refund")
            .setMessage("Have you initiated the refund of ₹${String.format("%.2f", currentOrder?.totalPrice ?: 0.0)} to UPI ID: ${currentOrder?.userUpiId}?\n\nThis will mark the order as Refunded.")
            .setPositiveButton("Yes, Marked as Refunded") { _, _ ->
                updateStatus(Constants.STATUS_REFUNDED)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun fetchOrderDetails(id: String) {
        db.collection(Constants.ORDERS_COLLECTION).document(id).addSnapshotListener { document, _ ->
            currentOrder = document?.toObject(Order::class.java)
            if (currentOrder != null) {
                displayOrderDetails(currentOrder!!)
                updateUIBasedOnStatus(currentOrder!!.status)
            }
        }
    }

    private fun updateUIBasedOnStatus(status: String) {
        // Handle location buttons
        if (status == Constants.STATUS_OUT_FOR_DELIVERY) {
            binding.btnShareLocation.visibility = View.VISIBLE
        } else {
            binding.btnShareLocation.visibility = View.GONE
            if (isSharingLocation) stopLocationService()
        }

        if (currentOrder?.latitude != null && currentOrder?.longitude != null) {
            binding.btnViewLocation.visibility = View.VISIBLE
        } else {
            binding.btnViewLocation.visibility = View.GONE
        }

        // Handle Refund button visibility
        if (status == Constants.STATUS_REFUND_PENDING) {
            binding.btnMarkRefunded.visibility = View.VISIBLE
        } else {
            binding.btnMarkRefunded.visibility = View.GONE
        }
        
        // Hide other action buttons if order is cancelled or refunded
        if (status == Constants.STATUS_CANCELLED || status == Constants.STATUS_REFUNDED) {
            binding.btnOutForDelivery.visibility = View.GONE
            binding.btnServed.visibility = View.GONE
            binding.btnNotServed.visibility = View.GONE
        } else {
            binding.btnOutForDelivery.visibility = if (currentOrder?.orderType == "Home Delivery") View.VISIBLE else View.GONE
            binding.btnServed.visibility = View.VISIBLE
            binding.btnNotServed.visibility = View.VISIBLE
        }
    }

    private fun displayOrderDetails(order: Order) {
        binding.tvOrderTitle.text = "Order #${order.orderId?.takeLast(5)}"
        
        val typeStr = when(order.orderType) {
            "Dine-in" -> "Dine-in (Table: ${order.tableNumber})"
            "Takeaway" -> "Takeaway"
            else -> "Home Delivery"
        }
        
        binding.tvCustomerDetails.text = "Type: $typeStr\nName: ${order.userName}\nPhone: ${order.userPhone}\nAddress: ${order.userAddress}"
        
        val itemsText = StringBuilder()
        order.items?.forEach { item ->
            itemsText.append("${item.itemName} x ${item.quantity} (₹${item.itemPrice})\n")
        }
        binding.tvOrderItems.text = itemsText.toString()
        binding.tvTotalAmount.text = "₹${String.format("%.2f", order.totalPrice)}"
        binding.tvPaymentType.text = order.paymentType

        if (order.paymentType == "Online" && !order.userUpiId.isNullOrEmpty()) {
            binding.layoutUserUpi.visibility = View.VISIBLE
            binding.tvUserUpiId.text = order.userUpiId
        } else {
            binding.layoutUserUpi.visibility = View.GONE
        }
    }

    private fun viewDeliveryLocation() {
        val lat = currentOrder?.latitude
        val lng = currentOrder?.longitude
        if (lat != null && lng != null) {
            val uri = Uri.parse("google.navigation:q=$lat,$lng")
            val mapIntent = Intent(Intent.ACTION_VIEW, uri)
            mapIntent.setPackage("com.google.android.apps.maps")
            if (mapIntent.resolveActivity(packageManager) != null) {
                startActivity(mapIntent)
            } else {
                Toast.makeText(this, "Google Maps app not found", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateStatus(status: String) {
        if (orderId != null) {
            val updates = hashMapOf<String, Any>(
                "status" to status
            )

            db.collection(Constants.ORDERS_COLLECTION).document(orderId!!)
                .update(updates)
                .addOnSuccessListener {
                    Toast.makeText(this, "Status updated to $status", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Failed to update status", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun startLocationService() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 1001)
            return
        }

        val serviceIntent = Intent(this, LocationService::class.java)
        serviceIntent.putExtra(Constants.EXTRA_ORDER_ID, orderId)
        ContextCompat.startForegroundService(this, serviceIntent)
        
        isSharingLocation = true
        binding.btnShareLocation.text = "Stop Sharing Location"
        Toast.makeText(this, "Started sharing live location", Toast.LENGTH_SHORT).show()
    }

    private fun stopLocationService() {
        val serviceIntent = Intent(this, LocationService::class.java)
        serviceIntent.action = "STOP_LOCATION_SERVICE"
        startService(serviceIntent)
        
        isSharingLocation = false
        binding.btnShareLocation.text = "Share Live Location"
        Toast.makeText(this, "Stopped sharing location", Toast.LENGTH_SHORT).show()
    }
}
