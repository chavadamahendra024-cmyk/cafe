package com.example.cafeapp.utils

import android.app.Activity
import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import com.example.cafeapp.R

object ThemeHelper {

    private const val PREFS_NAME = "ThemePrefs"
    private const val KEY_THEME = "theme"

    fun applyTheme(activity: Activity) {
        val sharedPreferences = activity.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val theme = sharedPreferences.getInt(KEY_THEME, AppCompatDelegate.MODE_NIGHT_NO)
        AppCompatDelegate.setDefaultNightMode(theme)
        activity.setTheme(R.style.Theme_CafeApp)
    }

    fun setLightMode(context: Context) {
        saveTheme(context, AppCompatDelegate.MODE_NIGHT_NO)
    }

    fun setDarkMode(context: Context) {
        saveTheme(context, AppCompatDelegate.MODE_NIGHT_YES)
    }

    fun setSystemMode(context: Context) {
        saveTheme(context, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
    }

    private fun saveTheme(context: Context, mode: Int) {
        val sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        sharedPreferences.edit().putInt(KEY_THEME, mode).apply()
        AppCompatDelegate.setDefaultNightMode(mode)
    }

    fun isDarkMode(context: Context): Boolean {
        return getNightMode(context) == AppCompatDelegate.MODE_NIGHT_YES
    }

    fun getNightMode(context: Context): Int {
        val sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return sharedPreferences.getInt(KEY_THEME, AppCompatDelegate.MODE_NIGHT_NO)
    }

    fun getThemeColor(context: Context): String {
        return "Purple" // Default for now
    }

    fun updateGlobalTheme(color: String, mode: Int, onComplete: () -> Unit) {
        // This was previously syncing to Firestore, for now we just complete
        onComplete()
    }
}
