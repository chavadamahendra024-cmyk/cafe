package com.example.cafeapp.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.cafeapp.admin.AdminDashboardActivity
import com.example.cafeapp.databinding.ActivityAdminLoginBinding
import com.example.cafeapp.utils.Constants
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AdminLoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAdminLoginBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        // Double click on the Admin Icon to auto-login with default credentials
        binding.ivAdminIcon.setOnClickListener(object : View.OnClickListener {
            private var lastClickTime: Long = 0
            private val DOUBLE_CLICK_TIME_DELTA: Long = 300 // milliseconds

            override fun onClick(v: View?) {
                val clickTime = System.currentTimeMillis()
                if (clickTime - lastClickTime < DOUBLE_CLICK_TIME_DELTA) {
                    // Double click detected
                    autoLogin()
                }
                lastClickTime = clickTime
            }
        })

        binding.btnLogin.setOnClickListener {
            val adminId = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            // Hardcoded Admin Credentials check
            if (adminId == "admin123@gmail.com" && password == "admin123") {
                navigateToAdminDashboard()
                return@setOnClickListener
            }

            // Fallback to Firebase Auth for other admin accounts
            if (adminId.isNotEmpty() && password.isNotEmpty()) {
                binding.progressBar.visibility = View.VISIBLE
                auth.signInWithEmailAndPassword(adminId, password)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            val uid = auth.currentUser?.uid
                            if (uid != null) {
                                checkAdminStatus(uid)
                            }
                        } else {
                            binding.progressBar.visibility = View.GONE
                            Toast.makeText(this, "Login Failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
            } else {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun autoLogin() {
        binding.etEmail.setText("admin123@gmail.com")
        binding.etPassword.setText("admin123")
        Toast.makeText(this, "Auto-filled Admin Credentials", Toast.LENGTH_SHORT).show()
        navigateToAdminDashboard()
    }

    private fun navigateToAdminDashboard() {
        Toast.makeText(this, "Admin Login Successful", Toast.LENGTH_SHORT).show()
        startActivity(Intent(this, AdminDashboardActivity::class.java))
        finish()
    }

    private fun checkAdminStatus(uid: String) {
        db.collection(Constants.USERS_COLLECTION).document(uid).get()
            .addOnSuccessListener { document ->
                binding.progressBar.visibility = View.GONE
                if (document.exists()) {
                    val isAdmin = document.getBoolean("isAdmin") ?: false
                    if (isAdmin) {
                        navigateToAdminDashboard()
                    } else {
                        auth.signOut()
                        Toast.makeText(this, "You are not an admin", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    auth.signOut()
                    Toast.makeText(this, "User record not found", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this, "Error checking admin status", Toast.LENGTH_SHORT).show()
            }
    }
}
