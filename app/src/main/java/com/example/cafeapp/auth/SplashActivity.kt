package com.example.cafeapp.auth

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.GestureDetector
import android.view.MotionEvent
import androidx.appcompat.app.AppCompatActivity
import com.example.cafeapp.databinding.ActivitySplashBinding
import com.example.cafeapp.user.home.UserHomeActivity
import com.example.cafeapp.utils.ThemeHelper
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth

class SplashActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySplashBinding
    private lateinit var gestureDetector: GestureDetector
    private var isAdminNavigationTriggered = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        try {
            FirebaseApp.initializeApp(this)
            ThemeHelper.applyTheme(this)
            
            binding = ActivitySplashBinding.inflate(layoutInflater)
            setContentView(binding.root)

            setupDoubleTapListener()

            Handler(Looper.getMainLooper()).postDelayed({
                if (!isAdminNavigationTriggered) {
                    navigateToNextScreen()
                }
            }, 3000)
            
        } catch (e: Exception) {
            Log.e("SplashActivity", "Error: ${e.message}")
            navigateToNextScreen()
        }
    }

    private fun setupDoubleTapListener() {
        gestureDetector = GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onDoubleTap(e: MotionEvent): Boolean {
                isAdminNavigationTriggered = true
                val intent = Intent(this@SplashActivity, AdminLoginActivity::class.java)
                startActivity(intent)
                finish()
                return true
            }
        })
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        return gestureDetector.onTouchEvent(event) || super.onTouchEvent(event)
    }

    private fun navigateToNextScreen() {
        val user = FirebaseAuth.getInstance().currentUser
        if (user != null) {
            // Check if the user is an admin or a normal user. 
            // For now, redirecting to UserHome as requested (hidden admin login via double-tap)
            val intent = Intent(this, UserHomeActivity::class.java)
            startActivity(intent)
        } else {
            // Default to User Login
            val intent = Intent(this, UserLoginActivity::class.java)
            startActivity(intent)
        }
        finish()
    }
}
