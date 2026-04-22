package com.example.cafeapp.user.home

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.animation.AnimationUtils
import android.view.animation.LayoutAnimationController
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.viewpager2.widget.ViewPager2
import com.example.cafeapp.R
import com.example.cafeapp.databinding.ActivityUserHomeBinding
import com.example.cafeapp.model.CartItem
import com.example.cafeapp.model.Item
import com.example.cafeapp.model.Offer
import com.example.cafeapp.user.cart.CartActivity
import com.example.cafeapp.user.details.ItemDetailActivity
import com.example.cafeapp.user.profile.ProfileActivity
import com.example.cafeapp.utils.Constants
import com.example.cafeapp.utils.ThemeHelper
import com.google.android.material.chip.Chip
import com.google.android.material.tabs.TabLayoutMediator
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class UserHomeActivity : AppCompatActivity() {
    private lateinit var binding: ActivityUserHomeBinding
    private lateinit var adapter: ItemAdapter
    private lateinit var offerSliderAdapter: OfferSliderAdapter
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private var allItems = listOf<Item>()
    private var currentFilteredItems = listOf<Item>()
    private var cafePhoneNumber = Constants.CAFE_PHONE_NUMBER
    private var openingTime = "09:00"
    private var closingTime = "22:00"

    private val sliderHandler = Handler(Looper.getMainLooper())
    private val sliderRunnable = Runnable {
        val count = offerSliderAdapter.itemCount
        if (count > 0) {
            val current = binding.viewPagerOffers.currentItem
            val next = if (current >= (count - 1)) 0 else current + 1
            binding.viewPagerOffers.setCurrentItem(next, true)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeHelper.applyTheme(this)
        super.onCreate(savedInstanceState)
        binding = ActivityUserHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        setupRecyclerView()
        setupOfferSlider()
        setupCategoryFiltering()
        fetchItems()
        fetchStoreSettings()
        fetchOffers()

        binding.fabCart.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }

        binding.fabCall.setOnClickListener {
            val intent = Intent(Intent.ACTION_DIAL)
            intent.data = Uri.parse("tel:$cafePhoneNumber")
            startActivity(intent)
        }
    }

    private fun setupOfferSlider() {
        offerSliderAdapter = OfferSliderAdapter(emptyList()) { offer ->
            if (isStoreOpen()) {
                if (offer.itemIds.isNotEmpty()) {
                    val itemId = offer.itemIds.first()
                    db.collection(Constants.ITEMS_COLLECTION).document(itemId).get()
                        .addOnSuccessListener { doc ->
                            val item = doc.toObject(Item::class.java)
                            item?.let {
                                if (isAvailable(it.category)) {
                                    val intent = Intent(this, ItemDetailActivity::class.java)
                                    intent.putExtra(Constants.EXTRA_ITEM, it)
                                    intent.putExtra("EXTRA_DISCOUNT", offer.discountPercentage)
                                    startActivity(intent)
                                } else {
                                    showItemNotAvailableMessage(it.category)
                                }
                            }
                        }
                }
            } else {
                showStoreClosedMessage()
            }
        }
        binding.viewPagerOffers.adapter = offerSliderAdapter
        
        binding.viewPagerOffers.setPageTransformer { page, position ->
            page.apply {
                val absPos = Math.abs(position)
                scaleY = 0.85f + (1 - absPos) * 0.15f
                alpha = 0.5f + (1 - absPos) * 0.5f
            }
        }

        binding.viewPagerOffers.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                sliderHandler.removeCallbacks(sliderRunnable)
                sliderHandler.postDelayed(sliderRunnable, 3000)
            }
        })

        TabLayoutMediator(binding.tabLayoutIndicator, binding.viewPagerOffers) { _, _ -> }.attach()
    }

    private fun isStoreOpen(): Boolean {
        try {
            val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
            val now = Calendar.getInstance()
            val currentTime = sdf.format(now.time)
            return currentTime >= openingTime && currentTime <= closingTime
        } catch (e: Exception) {
            return true
        }
    }

    private fun isAvailable(category: String?): Boolean {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (category) {
            "Breakfast" -> hour in 7..11
            "Lunch" -> hour in 12..15
            "Dinner" -> hour in 19..23
            else -> true
        }
    }

    private fun showStoreClosedMessage() {
        Toast.makeText(this, "Cafe is currently CLOSED. Opening hours: $openingTime to $closingTime", Toast.LENGTH_LONG).show()
    }

    private fun showItemNotAvailableMessage(category: String?) {
        val message = when (category) {
            "Breakfast" -> "Breakfast items are only available from 07:00 to 11:00 AM"
            "Lunch" -> "Lunch items are only available from 12:00 to 03:00 PM"
            "Dinner" -> "Dinner items are only available from 07:00 to 11:00 PM"
            else -> "This item is currently not available"
        }
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    private fun fetchOffers() {
        db.collection("offers").addSnapshotListener { value, _ ->
            val offers = value?.toObjects(Offer::class.java) ?: emptyList()
            offerSliderAdapter.updateList(offers)
            adapter.updateOffers(offers)
        }
    }

    private fun fetchStoreSettings() {
        db.collection("settings").document("store_info").addSnapshotListener { document, _ ->
            if (document != null && document.exists()) {
                cafePhoneNumber = document.getString("contactNumber") ?: Constants.CAFE_PHONE_NUMBER
                openingTime = document.getString("openingTime") ?: "09:00"
                closingTime = document.getString("closingTime") ?: "22:00"
                updateStoreStatusUI()
            }
        }
    }

    private fun updateStoreStatusUI() {
        if (!isStoreOpen()) {
            binding.tvStoreStatus.visibility = View.VISIBLE
            binding.tvStoreStatus.text = "Cafe is Closed. Opens at $openingTime"
        } else {
            binding.tvStoreStatus.visibility = View.GONE
        }
    }

    private fun setupCategoryFiltering() {
        binding.categoryChipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            val checkedId = checkedIds.firstOrNull()
            if (checkedId != null) {
                val chip = group.findViewById<Chip>(checkedId)
                filterByCategory(chip.text.toString())
            }
        }
    }

    private fun filterByCategory(category: String) {
        currentFilteredItems = if (category == "All") {
            allItems
        } else {
            allItems.filter { it.category == category }
        }
        adapter.updateList(currentFilteredItems)
        binding.rvItems.scheduleLayoutAnimation()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.home_menu, menu)
        val searchItem = menu?.findItem(R.id.action_search)
        val searchView = searchItem?.actionView as? SearchView
        searchView?.queryHint = "Search items..."
        searchView?.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean { return false }
            override fun onQueryTextChange(newText: String?): Boolean {
                filterBySearch(newText)
                return true
            }
        })
        return true
    }

    private fun filterBySearch(query: String?) {
        val filteredList = if (query.isNullOrEmpty()) {
            currentFilteredItems
        } else {
            currentFilteredItems.filter { it.name?.contains(query, ignoreCase = true) == true }
        }
        adapter.updateList(filteredList)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_cart -> { startActivity(Intent(this, CartActivity::class.java)); true }
            R.id.action_profile -> { startActivity(Intent(this, ProfileActivity::class.java)); true }
            R.id.action_orders -> { startActivity(Intent(this, UserOrdersActivity::class.java)); true }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun setupRecyclerView() {
        adapter = ItemAdapter(allItems, { item, discount ->
            if (isStoreOpen()) {
                if (isAvailable(item.category)) {
                    val intent = Intent(this, ItemDetailActivity::class.java)
                    intent.putExtra(Constants.EXTRA_ITEM, item)
                    intent.putExtra("EXTRA_DISCOUNT", discount)
                    startActivity(intent)
                } else {
                    showItemNotAvailableMessage(item.category)
                }
            } else {
                showStoreClosedMessage()
            }
        }, { item, price ->
            if (isStoreOpen()) {
                if (isAvailable(item.category)) {
                    addToCart(item, price)
                } else {
                    showItemNotAvailableMessage(item.category)
                }
            } else {
                showStoreClosedMessage()
            }
        })
        binding.rvItems.layoutManager = GridLayoutManager(this, 2)
        binding.rvItems.adapter = adapter
        
        val animation = AnimationUtils.loadAnimation(this, android.R.anim.slide_in_left)
        val controller = LayoutAnimationController(animation)
        binding.rvItems.layoutAnimation = controller
    }

    private fun fetchItems() {
        db.collection(Constants.ITEMS_COLLECTION)
            .addSnapshotListener { value, error ->
                if (error != null) { return@addSnapshotListener }
                allItems = value?.toObjects(Item::class.java) ?: emptyList()
                val checkedChipId = binding.categoryChipGroup.checkedChipId
                if (checkedChipId != -1) {
                    val chip = findViewById<Chip>(checkedChipId)
                    filterByCategory(chip.text.toString())
                } else {
                    currentFilteredItems = allItems
                    adapter.updateList(allItems)
                }
                binding.rvItems.scheduleLayoutAnimation()
            }
    }

    private fun addToCart(item: Item, finalPrice: Double) {
        val userId = auth.currentUser?.uid ?: return
        val cartItem = CartItem(item.id, item.name, finalPrice, item.image, 1)
        db.collection(Constants.USERS_COLLECTION).document(userId)
            .collection(Constants.CART_COLLECTION).document(item.id!!)
            .set(cartItem)
            .addOnSuccessListener {
                Toast.makeText(this, "Added to cart at offer price!", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, CartActivity::class.java))
            }
    }

    override fun onPause() {
        super.onPause()
        sliderHandler.removeCallbacks(sliderRunnable)
    }

    override fun onResume() {
        super.onResume()
        sliderHandler.postDelayed(sliderRunnable, 3000)
    }
}
