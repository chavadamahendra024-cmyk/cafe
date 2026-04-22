package com.example.cafeapp.auth

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.cafeapp.admin.AdminDashboardActivity
import com.example.cafeapp.databinding.ActivityUserLoginBinding
import com.example.cafeapp.user.home.UserHomeActivity
import com.example.cafeapp.utils.Constants
import com.example.cafeapp.utils.ThemeHelper
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class UserLoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityUserLoginBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeHelper.applyTheme(this)
        super.onCreate(savedInstanceState)
        binding = ActivityUserLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        // Double click on the User Icon to auto-login with default credentials
        binding.ivUserIcon.setOnClickListener(object : View.OnClickListener {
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
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (email.isNotEmpty() && password.isNotEmpty()) {
                if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    Toast.makeText(this, "Please enter a valid email", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                
                binding.progressBar.visibility = View.VISIBLE
                auth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            checkUserRoleAndNavigate(auth.currentUser?.uid)
                        } else {
                            binding.progressBar.visibility = View.GONE
                            Toast.makeText(this, "Login Failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
            } else {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnCreateAccount.setOnClickListener {
            startActivity(Intent(this, UserSignupActivity::class.java))
        }

        binding.tvForgotPassword.setOnClickListener {
            showForgotPasswordDialog()
        }
    }

    private fun autoLogin() {
        binding.etEmail.setText("user@gmail.com")
        binding.etPassword.setText("user123")
        Toast.makeText(this, "Auto-filled User Credentials", Toast.LENGTH_SHORT).show()
        
        // Optionally trigger login button click
        binding.btnLogin.performClick()
    }

    private fun showForgotPasswordDialog() {
        val context = this
        val margin = (24 * resources.displayMetrics.density).toInt()
        
        val container = FrameLayout(context)
        val lp = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        lp.setMargins(margin, margin / 2, margin, 0)
        container.layoutParams = lp

        val til = TextInputLayout(context)
        til.hint = "Registered Email"
        til.boxBackgroundMode = TextInputLayout.BOX_BACKGROUND_OUTLINE
        val radius = 12f * resources.displayMetrics.density
        til.setBoxCornerRadii(radius, radius, radius, radius)

        val et = TextInputEditText(til.context)
        et.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        
        // Pre-fill email if already entered in login screen
        val currentEmail = binding.etEmail.text.toString().trim()
        if (currentEmail.isNotEmpty()) {
            et.setText(currentEmail)
        }
        
        til.addView(et)
        container.addView(til)

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle("Forgot Password?")
            .setMessage("Enter your email address and we will send you a link to reset your password.")
            .setView(container)
            .setPositiveButton("Send Reset Link", null)
            .setNegativeButton("Cancel", null)
            .create()

        dialog.show()

        dialog.getButton(android.content.DialogInterface.BUTTON_POSITIVE).setOnClickListener {
            val email = et.text.toString().trim()
            if (email.isEmpty()) {
                til.error = "Email is required"
                til.isErrorEnabled = true
            } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                til.error = "Enter a valid email address"
                til.isErrorEnabled = true
            } else {
                til.error = null
                til.isErrorEnabled = false
                dialog.getButton(android.content.DialogInterface.BUTTON_POSITIVE).isEnabled = false
                
                auth.sendPasswordResetEmail(email)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            Toast.makeText(this, "Reset link sent to $email. Please check your inbox (and spam).", Toast.LENGTH_LONG).show()
                            dialog.dismiss()
                        } else {
                            dialog.getButton(android.content.DialogInterface.BUTTON_POSITIVE).isEnabled = true
                            Toast.makeText(this, "Error: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
            }
        }
    }

    private fun checkUserRoleAndNavigate(uid: String?) {
        if (uid == null) return
        db.collection(Constants.USERS_COLLECTION).document(uid).get()
            .addOnSuccessListener { document ->
                binding.progressBar.visibility = View.GONE
                if (document.exists()) {
                    val isAdmin = document.getBoolean("isAdmin") ?: false
                    if (isAdmin) {
                        startActivity(Intent(this, AdminDashboardActivity::class.java))
                    } else {
                        startActivity(Intent(this, UserHomeActivity::class.java))
                    }
                    finish()
                } else {
                    Toast.makeText(this, "User record not found", Toast.LENGTH_SHORT).show()
                    auth.signOut()
                }
            }
            .addOnFailureListener {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this, "Error fetching user data", Toast.LENGTH_SHORT).show()
            }
    }
}
