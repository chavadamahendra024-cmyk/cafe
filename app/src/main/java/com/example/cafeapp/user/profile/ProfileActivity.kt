package com.example.cafeapp.user.profile

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.example.cafeapp.auth.UserLoginActivity
import com.example.cafeapp.databinding.ActivityProfileBinding
import com.example.cafeapp.model.User
import com.example.cafeapp.utils.Constants
import com.example.cafeapp.utils.ThemeHelper
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ProfileActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProfileBinding
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private var currentUser: User? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeHelper.applyTheme(this)
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        // Hide System/Auto mode for users as requested
        binding.btnSystemMode.visibility = View.GONE
        binding.cardSystemStats.visibility = View.GONE

        // Setting up Dark Mode / Light Mode toggle
        if (ThemeHelper.isDarkMode(this)) {
            binding.toggleNightMode.check(binding.btnDarkMode.id)
        } else {
            binding.toggleNightMode.check(binding.btnLightMode.id)
        }

        binding.toggleNightMode.addOnButtonCheckedListener { group, checkedId, isChecked ->
            if (isChecked) {
                when (checkedId) {
                    binding.btnLightMode.id -> {
                        ThemeHelper.setLightMode(this)
                        recreate()
                    }
                    binding.btnDarkMode.id -> {
                        ThemeHelper.setDarkMode(this)
                        recreate()
                    }
                }
            }
        }
        
        loadUserData()

        binding.btnUpdateProfile.setOnClickListener {
            validateAndUpdate()
        }

        binding.btnLogout.setOnClickListener {
            auth.signOut()
            val intent = Intent(this, UserLoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun loadUserData() {
        val uid = auth.currentUser?.uid ?: return
        db.collection(Constants.USERS_COLLECTION).document(uid).get()
            .addOnSuccessListener { document ->
                currentUser = document.toObject(User::class.java)
                currentUser?.let {
                    binding.etName.setText(it.name)
                    binding.etEmail.setText(it.email)
                    binding.etPhone.setText(it.phone)
                    binding.etAddress.setText(it.address)
                }
            }
    }

    private fun validateAndUpdate() {
        val name = binding.etName.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()
        val address = binding.etAddress.text.toString().trim()

        if (name.isEmpty() || phone.isEmpty() || address.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        binding.progressBar.visibility = View.VISIBLE
        binding.btnUpdateProfile.isEnabled = false

        saveToFirestore(name, phone, address)
    }

    private fun saveToFirestore(name: String, phone: String, address: String) {
        val uid = auth.currentUser?.uid ?: return
        val updatedUser = User(
            uid = uid,
            name = name,
            email = currentUser?.email,
            phone = phone,
            address = address,
            profileImage = currentUser?.profileImage,
            isAdmin = currentUser?.isAdmin ?: false
        )

        db.collection(Constants.USERS_COLLECTION).document(uid)
            .set(updatedUser)
            .addOnSuccessListener {
                binding.progressBar.visibility = View.GONE
                binding.btnUpdateProfile.isEnabled = true
                Toast.makeText(this, "Profile updated successfully", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                binding.progressBar.visibility = View.GONE
                binding.btnUpdateProfile.isEnabled = true
                Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show()
            }
    }
}
