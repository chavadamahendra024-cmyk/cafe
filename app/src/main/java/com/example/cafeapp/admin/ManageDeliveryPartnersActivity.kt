package com.example.cafeapp.admin

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cafeapp.databinding.ActivityManageDeliveryPartnersBinding
import com.example.cafeapp.model.DeliveryPartner
import com.example.cafeapp.utils.Constants
import com.google.firebase.firestore.FirebaseFirestore

class ManageDeliveryPartnersActivity : AppCompatActivity() {
    private lateinit var binding: ActivityManageDeliveryPartnersBinding
    private lateinit var adapter: DeliveryPartnerAdapter
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityManageDeliveryPartnersBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        fetchPartners()

        binding.btnAddPartner.setOnClickListener {
            addPartner()
        }
    }

    private fun setupRecyclerView() {
        adapter = DeliveryPartnerAdapter(emptyList()) { partner ->
            // Optionally handle partner click (e.g., delete or edit)
        }
        binding.rvPartners.layoutManager = LinearLayoutManager(this)
        binding.rvPartners.adapter = adapter
    }

    private fun fetchPartners() {
        db.collection(Constants.PARTNERS_COLLECTION)
            .addSnapshotListener { value, error ->
                if (error != null) {
                    Toast.makeText(this, "Error fetching partners", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }
                val partners = value?.toObjects(DeliveryPartner::class.java) ?: emptyList()
                adapter.updateList(partners)
            }
    }

    private fun addPartner() {
        val name = binding.etPartnerName.text.toString().trim()
        val phone = binding.etPartnerPhone.text.toString().trim()
        val vehicle = binding.etVehicleNumber.text.toString().trim().uppercase()

        if (name.isEmpty() || phone.isEmpty() || vehicle.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        if (!isValidVehicleNumber(vehicle)) {
            Toast.makeText(this, "Invalid vehicle number. Format: AA11BB1111", Toast.LENGTH_LONG).show()
            return
        }

        val partnerId = db.collection(Constants.PARTNERS_COLLECTION).document().id
        val partner = DeliveryPartner(partnerId, name, phone, vehicle, true)

        db.collection(Constants.PARTNERS_COLLECTION).document(partnerId).set(partner)
            .addOnSuccessListener {
                Toast.makeText(this, "Partner added successfully", Toast.LENGTH_SHORT).show()
                clearFields()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to add partner", Toast.LENGTH_SHORT).show()
            }
    }

    private fun isValidVehicleNumber(vehicle: String): Boolean {
        // Format: 2 words, 2 numbers, 2 words, 4 numbers (e.g., MH12AB1234)
        val regex = "^[A-Z]{2}[0-9]{2}[A-Z]{2}[0-9]{4}$".toRegex()
        return vehicle.matches(regex)
    }

    private fun clearFields() {
        binding.etPartnerName.text.clear()
        binding.etPartnerPhone.text.clear()
        binding.etVehicleNumber.text.clear()
    }
}