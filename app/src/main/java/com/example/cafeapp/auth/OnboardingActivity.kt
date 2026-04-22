package com.example.cafeapp.auth

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.example.cafeapp.R
import com.example.cafeapp.databinding.ActivityOnboardingBinding
import com.example.cafeapp.utils.ThemeHelper
import com.google.android.material.tabs.TabLayoutMediator

class OnboardingActivity : AppCompatActivity() {
    private lateinit var binding: ActivityOnboardingBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeHelper.applyTheme(this)
        super.onCreate(savedInstanceState)
        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val onboardingItems = listOf(
            OnboardingItem(
                R.drawable.ic_cafe_logo,
                "Welcome to Premium Cafe",
                "Discover the finest coffee and snacks tailored just for you."
            ),
            OnboardingItem(
                R.drawable.ic_menu,
                "Easy Ordering",
                "Order your favorites with just a few taps. Dine-in, Takeaway, or Home Delivery!"
            ),
            OnboardingItem(
                R.drawable.tab_selector, // Placeholder for payment icon if needed
                "Quick Payments",
                "Pay securely with online methods or choose Cash on Delivery."
            )
        )

        binding.viewPager.adapter = OnboardingAdapter(onboardingItems)
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { _, _ -> }.attach()

        binding.btnNext.setOnClickListener {
            if (binding.viewPager.currentItem < onboardingItems.size - 1) {
                binding.viewPager.currentItem += 1
            } else {
                finishOnboarding()
            }
        }

        binding.tvSkip.setOnClickListener {
            finishOnboarding()
        }
    }

    private fun finishOnboarding() {
        val sharedPref = getSharedPreferences("cafe_app_prefs", Context.MODE_PRIVATE)
        sharedPref.edit().putBoolean("is_first_run", false).apply()
        startActivity(Intent(this, LoginChoiceActivity::class.java))
        finish()
    }

    data class OnboardingItem(val image: Int, val title: String, val desc: String)

    class OnboardingAdapter(private val items: List<OnboardingItem>) :
        RecyclerView.Adapter<OnboardingAdapter.OnboardingViewHolder>() {

        class OnboardingViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val image = view.findViewById<ImageView>(R.id.ivOnboarding)
            val title = view.findViewById<TextView>(R.id.tvTitle)
            val desc = view.findViewById<TextView>(R.id.tvDesc)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OnboardingViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_onboarding, parent, false)
            return OnboardingViewHolder(view)
        }

        override fun onBindViewHolder(holder: OnboardingViewHolder, position: Int) {
            val item = items[position]
            holder.image.setImageResource(item.image)
            holder.title.text = item.title
            holder.desc.text = item.desc
        }

        override fun getItemCount() = items.size
    }
}
