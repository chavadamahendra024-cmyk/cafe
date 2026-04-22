package com.example.cafeapp.auth

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.cafeapp.databinding.ActivityLoginChoiceBinding
import com.example.cafeapp.user.home.UserHomeActivity
import com.example.cafeapp.admin.AdminDashboardActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class LoginChoiceActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginChoiceBinding
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Auto-login check
        val currentUser = auth.currentUser
        if (currentUser != null) {
            checkUserRoleAndNavigate(currentUser.uid)
            return
        }

        binding = ActivityLoginChoiceBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnUserLogin.setOnClickListener {
            startActivity(Intent(this, UserLoginActivity::class.java))
        }

        binding.btnAdminLogin.setOnClickListener {
            startActivity(Intent(this, AdminLoginActivity::class.java))
        }
    }

    private fun checkUserRoleAndNavigate(uid: String) {
        // Check in users collection (for both normal users and admins)
        db.collection("users").document(uid).get()
            .addOnSuccessListener { userDoc ->
                if (userDoc.exists()) {
                    val isAdmin = userDoc.getBoolean("isAdmin") ?: false
                    if (isAdmin) {
                        startActivity(Intent(this, AdminDashboardActivity::class.java))
                    } else {
                        startActivity(Intent(this, UserHomeActivity::class.java))
                    }
                } else {
                    startActivity(Intent(this, UserLoginActivity::class.java))
                }
                finish()
            }
            .addOnFailureListener {
                startActivity(Intent(this, UserLoginActivity::class.java))
                finish()
            }
    }
}
