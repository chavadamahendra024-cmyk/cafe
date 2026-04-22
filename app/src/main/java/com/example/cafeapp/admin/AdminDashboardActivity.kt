package com.example.cafeapp.admin

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import com.example.cafeapp.R
import com.example.cafeapp.auth.UserLoginActivity
import com.example.cafeapp.databinding.ActivityAdminDashboardBinding
import com.example.cafeapp.model.Offer
import com.example.cafeapp.model.Order
import com.example.cafeapp.utils.Constants
import com.example.cafeapp.utils.ThemeHelper
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AdminDashboardActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAdminDashboardBinding
    private val db = FirebaseFirestore.getInstance()
    private val calendar = Calendar.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeHelper.applyTheme(this)
        super.onCreate(savedInstanceState)
        binding = ActivityAdminDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        setupNavigationDrawer()
        setupQuickActions()
        fetchSalesReport(calendar.timeInMillis) // Initial fetch for today
        initializeDefaultOffers()

        binding.btnSelectDate.setOnClickListener {
            showDatePicker()
        }
        
        binding.cardSales.setOnClickListener {
            showDatePicker()
        }
    }

    private fun showDatePicker() {
        val datePickerDialog = DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                calendar.set(year, month, dayOfMonth)
                val selectedTime = calendar.timeInMillis
                
                // Update UI Title
                val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                val today = Calendar.getInstance()
                if (year == today.get(Calendar.YEAR) && month == today.get(Calendar.MONTH) && dayOfMonth == today.get(Calendar.DAY_OF_MONTH)) {
                    binding.tvSalesTitle.text = "Today's Total Sales"
                } else {
                    binding.tvSalesTitle.text = "Sales for ${sdf.format(calendar.time)}"
                }
                
                fetchSalesReport(selectedTime)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        datePickerDialog.show()
    }

    private fun initializeDefaultOffers() {
        val offersCollection = db.collection("offers")
        offersCollection.get().addOnSuccessListener { documents ->
            if (documents.isEmpty) {
                val defaultOffers = listOf(
                    Offer(
                        id = "offer1",
                        title = "30% OFF on Masala Dosa",
                        imageUrl = "https://images.unsplash.com/photo-1589302168068-964664d93dc0?w=500",
                        description = "Get 30% discount on our special Masala Dosa!",
                        discountPercentage = 30,
                        itemIds = listOf("b1")
                    ),
                    Offer(
                        id = "offer2",
                        title = "30% OFF on Paneer Butter Masala",
                        imageUrl = "https://images.unsplash.com/photo-1565557623262-b51c2513a641?w=500",
                        description = "Enjoy 30% OFF on rich Paneer Butter Masala.",
                        discountPercentage = 30,
                        itemIds = listOf("l1")
                    ),
                    Offer(
                        id = "offer3",
                        title = "30% OFF on Veg Dum Biryani",
                        imageUrl = "https://images.unsplash.com/photo-1563379091339-03b11ea60b8b?w=500",
                        description = "Try our Veg Biryani with 30% flat discount!",
                        discountPercentage = 30,
                        itemIds = listOf("l2")
                    ),
                    Offer(
                        id = "offer4",
                        title = "30% OFF on Dal Makhani",
                        imageUrl = "https://images.unsplash.com/photo-1546833999-b9f581a1996d?w=500",
                        description = "Creamy Dal Makhani at 30% OFF.",
                        discountPercentage = 30,
                        itemIds = listOf("l3")
                    ),
                    Offer(
                        id = "offer5",
                        title = "30% OFF on Mango Lassi",
                        imageUrl = "https://images.unsplash.com/photo-1541658016709-82737e58dbec?w=500",
                        description = "Refreshing Mango Lassi with 30% discount.",
                        discountPercentage = 30,
                        itemIds = listOf("d3")
                    )
                )
                
                for (offer in defaultOffers) {
                    offersCollection.document(offer.id!!).set(offer)
                }
            }
        }
    }

    private fun setupQuickActions() {
        binding.btnNavOrders.setOnClickListener {
            startActivity(Intent(this, ManageOrdersActivity::class.java))
        }
        binding.btnNavItems.setOnClickListener {
            startActivity(Intent(this, AllItemsActivity::class.java))
        }
        binding.btnNavStoreSettings.setOnClickListener {
            startActivity(Intent(this, AdminStoreSettingsActivity::class.java))
        }
        binding.btnNavRefunds.setOnClickListener {
            val intent = Intent(this, ManageOrdersActivity::class.java)
            intent.putExtra("filter_status", Constants.STATUS_REFUND_PENDING)
            startActivity(intent)
        }
        binding.btnNavOffers.setOnClickListener {
            startActivity(Intent(this, ManageOffersActivity::class.java))
        }
        binding.btnNavLogout.setOnClickListener {
            logout()
        }
    }

    private fun setupNavigationDrawer() {
        val toggle = ActionBarDrawerToggle(
            this, binding.drawerLayout, binding.toolbar,
            R.string.navigation_drawer_open, R.string.navigation_drawer_close
        )
        binding.drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        binding.navigationView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_profile -> startActivity(Intent(this, AdminProfileActivity::class.java))
                R.id.nav_manage_offers -> startActivity(Intent(this, ManageOffersActivity::class.java))
                R.id.nav_add_item -> startActivity(Intent(this, AddItemActivity::class.java))
                R.id.nav_manage_items -> startActivity(Intent(this, AllItemsActivity::class.java))
                R.id.nav_manage_orders -> startActivity(Intent(this, ManageOrdersActivity::class.java))
                R.id.nav_manage_refunds -> {
                    val intent = Intent(this, ManageOrdersActivity::class.java)
                    intent.putExtra("filter_status", Constants.STATUS_REFUND_PENDING)
                    startActivity(intent)
                }
                R.id.nav_store_settings -> startActivity(Intent(this, AdminStoreSettingsActivity::class.java))
                R.id.nav_logout -> logout()
            }
            binding.drawerLayout.closeDrawer(GravityCompat.START)
            true
        }
    }

    private fun logout() {
        FirebaseAuth.getInstance().signOut()
        val intent = Intent(this, UserLoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun fetchSalesReport(timeInMillis: Long) {
        val reportDate = Calendar.getInstance()
        reportDate.timeInMillis = timeInMillis
        reportDate.set(Calendar.HOUR_OF_DAY, 0)
        reportDate.set(Calendar.MINUTE, 0)
        reportDate.set(Calendar.SECOND, 0)
        reportDate.set(Calendar.MILLISECOND, 0)
        
        val startTime = reportDate.timeInMillis
        val endTime = startTime + (24 * 60 * 60 * 1000) // End of that day

        db.collection(Constants.ORDERS_COLLECTION)
            .whereGreaterThanOrEqualTo("timestamp", startTime)
            .whereLessThan("timestamp", endTime)
            .addSnapshotListener { value, error ->
                if (error != null) {
                    Toast.makeText(this, "Error fetching sales: ${error.message}", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                val orders = value?.toObjects(Order::class.java) ?: emptyList()
                var totalSales = 0.0
                var successCount = 0
                orders.forEach { order ->
                    if (order.status == Constants.STATUS_SERVED || order.status == Constants.STATUS_DELIVERED) {
                        totalSales += (order.totalPrice ?: 0.0)
                        successCount++
                    }
                }

                binding.tvTotalSales.text = String.format("₹%.2f", totalSales)
                binding.tvOrderCount.text = "$successCount Successful Orders"
            }
    }

    override fun onBackPressed() {
        if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
            binding.drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            super.onBackPressed()
        }
    }
}
