package com.example.cafeapp.partner.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.cafeapp.partner.PartnerDashboardActivity
import com.example.cafeapp.partner.databinding.ActivityPartnerSignupBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class PartnerSignupActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPartnerSignupBinding
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPartnerSignupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnSignup.setOnClickListener {
            registerPartner()
        }
    }

    private fun registerPartner() {
        val name = binding.etName.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()
        val vehicle = binding.etVehicle.text.toString().trim().uppercase()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        if (name.isEmpty() || phone.isEmpty() || vehicle.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        if (!isValidVehicleNumber(vehicle)) {
            Toast.makeText(this, "Invalid vehicle number format (e.g. MH12AB1234)", Toast.LENGTH_SHORT).show()
            return
        }

        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { authResult ->
                val partnerId = authResult.user?.uid ?: return@addOnSuccessListener
                val partnerData = hashMapOf(
                    "partnerId" to partnerId,
                    "name" to name,
                    "phoneNumber" to phone,
                    "vehicleNumber" to vehicle,
                    "email" to email,
                    "isAvailable" to true
                )

                db.collection("delivery_partners").document(partnerId)
                    .set(partnerData)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Registration successful", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this, PartnerDashboardActivity::class.java))
                        finish()
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Failed to save partner data", Toast.LENGTH_SHORT).show()
                    }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Registration failed: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun isValidVehicleNumber(vehicle: String): Boolean {
        val regex = "^[A-Z]{2}[0-9]{2}[A-Z]{2}[0-9]{4}$".toRegex()
        return vehicle.matches(regex)
    }
}