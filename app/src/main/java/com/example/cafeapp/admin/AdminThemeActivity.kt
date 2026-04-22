package com.example.cafeapp.admin

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.example.cafeapp.R
import com.example.cafeapp.databinding.ActivityAdminThemeBinding
import com.example.cafeapp.utils.ThemeHelper

class AdminThemeActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAdminThemeBinding
    private var selectedColor = "Coffee"
    private var selectedMode = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeHelper.applyTheme(this)
        super.onCreate(savedInstanceState)
        binding = ActivityAdminThemeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        loadCurrentSettings()
        setupListeners()
    }

    private fun loadCurrentSettings() {
        selectedColor = ThemeHelper.getThemeColor(this)
        selectedMode = ThemeHelper.getNightMode(this)

        when (selectedMode) {
            AppCompatDelegate.MODE_NIGHT_NO -> binding.toggleNightMode.check(R.id.btnLightMode)
            AppCompatDelegate.MODE_NIGHT_YES -> binding.toggleNightMode.check(R.id.btnDarkMode)
            else -> binding.toggleNightMode.check(R.id.btnSystemMode)
        }
    }

    private fun setupListeners() {
        binding.toggleNightMode.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                selectedMode = when (checkedId) {
                    R.id.btnLightMode -> AppCompatDelegate.MODE_NIGHT_NO
                    R.id.btnDarkMode -> AppCompatDelegate.MODE_NIGHT_YES
                    else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                }
            }
        }

        binding.themeCoffee.setOnClickListener { selectedColor = "Coffee"; updatePreview() }
        binding.themeGreen.setOnClickListener { selectedColor = "Green"; updatePreview() }
        binding.themeBlue.setOnClickListener { selectedColor = "Blue"; updatePreview() }
        binding.themeOrange.setOnClickListener { selectedColor = "Orange"; updatePreview() }
        binding.themePurple.setOnClickListener { selectedColor = "Purple"; updatePreview() }

        binding.btnApplyGlobal.setOnClickListener {
            ThemeHelper.updateGlobalTheme(selectedColor, selectedMode) {
                Toast.makeText(this, "Theme applied to all users!", Toast.LENGTH_SHORT).show()
                recreate()
            }
        }
    }

    private fun updatePreview() {
        Toast.makeText(this, "Selected $selectedColor theme", Toast.LENGTH_SHORT).show()
    }
}
