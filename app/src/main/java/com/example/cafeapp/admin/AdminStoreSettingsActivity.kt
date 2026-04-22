package com.example.cafeapp.admin

import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.cafeapp.databinding.ActivityAdminStoreSettingsBinding
import com.example.cafeapp.utils.ThemeHelper
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar
import java.util.Locale

class AdminStoreSettingsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAdminStoreSettingsBinding
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeHelper.applyTheme(this)
        super.onCreate(savedInstanceState)
        binding = ActivityAdminStoreSettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        setupTimePickers()
        loadCurrentSettings()

        binding.btnSaveSettings.setOnClickListener {
            saveSettings()
        }
    }

    private fun setupTimePickers() {
        binding.etOpeningTime.setOnClickListener {
            showTimePickerDialog { time -> binding.etOpeningTime.setText(time) }
        }
        binding.etClosingTime.setOnClickListener {
            showTimePickerDialog { time -> binding.etClosingTime.setText(time) }
        }
    }

    private fun showTimePickerDialog(onTimeSelected: (String) -> Unit) {
        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)

        TimePickerDialog(this, { _, selectedHour, selectedMinute ->
            val formattedTime = String.format(Locale.getDefault(), "%02d:%02d", selectedHour, selectedMinute)
            onTimeSelected(formattedTime)
        }, hour, minute, true).show()
    }

    private fun loadCurrentSettings() {
        db.collection("settings").document("store_info").get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    binding.etUpiId.setText(document.getString("upiId"))
                    binding.etContactNumber.setText(document.getString("contactNumber"))
                    binding.etOpeningTime.setText(document.getString("openingTime") ?: "09:00")
                    binding.etClosingTime.setText(document.getString("closingTime") ?: "22:00")
                }
            }
    }

    private fun saveSettings() {
        val upiId = binding.etUpiId.text.toString().trim()
        val contactNumber = binding.etContactNumber.text.toString().trim()
        val openingTime = binding.etOpeningTime.text.toString().trim()
        val closingTime = binding.etClosingTime.text.toString().trim()

        if (upiId.isEmpty() || contactNumber.isEmpty() || openingTime.isEmpty() || closingTime.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        val settings = hashMapOf(
            "upiId" to upiId,
            "contactNumber" to contactNumber,
            "openingTime" to openingTime,
            "closingTime" to closingTime
        )

        db.collection("settings").document("store_info")
            .set(settings)
            .addOnSuccessListener {
                Toast.makeText(this, "Settings saved successfully", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to save settings", Toast.LENGTH_SHORT).show()
            }
    }
}
