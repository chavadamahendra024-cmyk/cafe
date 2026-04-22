package com.example.cafeapp.admin

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cafeapp.databinding.ActivityManageOffersBinding
import com.example.cafeapp.model.Item
import com.example.cafeapp.model.Offer
import com.example.cafeapp.user.home.OfferAdapter
import com.example.cafeapp.utils.Constants
import com.example.cafeapp.utils.ThemeHelper
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Locale

class ManageOffersActivity : AppCompatActivity() {
    private lateinit var binding: ActivityManageOffersBinding
    private val db = FirebaseFirestore.getInstance()
    private var allItems = listOf<Item>()
    private var selectedItem: Item? = null
    private lateinit var currentOffersAdapter: OfferAdapter
    private var selectedImageUri: Uri? = null

    // Professional Image Picker
    private val imagePickerLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            Toast.makeText(this, "Image Selected from Gallery", Toast.LENGTH_SHORT).show()
            // In a real app, you'd upload to Firebase Storage here and get a URL
            // For now, we'll continue using the URL provided or the selected item's image
        }
    }

    private val requestPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
        if (isGranted) {
            imagePickerLauncher.launch("image/*")
        } else {
            Toast.makeText(this, "Permission denied to access gallery", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeHelper.applyTheme(this)
        super.onCreate(savedInstanceState)
        binding = ActivityManageOffersBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        setupRecyclerView()
        fetchItems()
        fetchCurrentOffers()
        setupListeners()
    }

    private fun setupRecyclerView() {
        currentOffersAdapter = OfferAdapter(emptyList()) { offer ->
            deleteOffer(offer)
        }
        binding.rvCurrentOffers.layoutManager = LinearLayoutManager(this)
        binding.rvCurrentOffers.adapter = currentOffersAdapter
    }

    private fun fetchItems() {
        db.collection(Constants.ITEMS_COLLECTION).get()
            .addOnSuccessListener { value ->
                allItems = value.toObjects(Item::class.java)
                setupItemSelection()
            }
    }

    private fun setupItemSelection() {
        val itemNames = allItems.map { it.name ?: "" }
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, itemNames)
        binding.autoCompleteItems.setAdapter(adapter)
        
        binding.autoCompleteItems.setOnItemClickListener { _, _, position, _ ->
            val itemName = adapter.getItem(position)
            selectedItem = allItems.find { it.name == itemName }
            updatePriceCalculation()
        }
    }

    private fun setupListeners() {
        binding.etDiscountPercent.addTextChangedListener {
            updatePriceCalculation()
        }

        binding.btnSaveOffer.setOnClickListener {
            validateAndSaveOffer()
        }
        
        // Button placeholder for gallery selection (can be added to XML)
        // For now, we'll assume the user uses URL or we can add a button in XML
    }

    private var calculatedOfferPrice: Double = 0.0

    private fun updatePriceCalculation() {
        val item = selectedItem
        val discountStr = binding.etDiscountPercent.text.toString()
        
        if (item != null) {
            val originalPrice = item.price ?: 0.0
            binding.tvOriginalPrice.text = String.format(Locale.getDefault(), "Original Price: ₹%.2f", originalPrice)
            
            if (discountStr.isNotEmpty()) {
                val discountPercent = discountStr.toDoubleOrNull() ?: 0.0
                val discountAmount = (originalPrice * discountPercent) / 100
                calculatedOfferPrice = originalPrice - discountAmount
                binding.tvOfferPrice.text = String.format(Locale.getDefault(), "Offer Price: ₹%.2f (%.0f%% Off)", calculatedOfferPrice, discountPercent)
            } else {
                calculatedOfferPrice = originalPrice
                binding.tvOfferPrice.text = "Offer Price: ₹0.00"
            }
        }
    }

    private fun fetchCurrentOffers() {
        db.collection("offers").addSnapshotListener { value, _ ->
            val offers = value?.toObjects(Offer::class.java) ?: emptyList()
            currentOffersAdapter.updateList(offers)
        }
    }

    private fun validateAndSaveOffer() {
        val title = binding.etOfferTitle.text.toString().trim()
        val discountStr = binding.etDiscountPercent.text.toString().trim()
        val customImageUrl = binding.etOfferImageUrl.text.toString().trim()

        if (title.isEmpty() || selectedItem == null || discountStr.isEmpty()) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show()
            return
        }

        val discountPercent = discountStr.toIntOrNull() ?: 0
        val finalImageUrl = if (customImageUrl.isNotEmpty()) customImageUrl else selectedItem?.image ?: ""

        val offerId = db.collection("offers").document().id
        val offer = Offer(
            id = offerId,
            title = title,
            imageUrl = finalImageUrl,
            description = "Special ${discountPercent}% discount on ${selectedItem?.name}",
            discountPercentage = discountPercent,
            itemIds = listOf(selectedItem?.id ?: ""),
            originalPrice = selectedItem?.price ?: 0.0,
            offerPrice = calculatedOfferPrice
        )

        binding.progressBar.visibility = View.VISIBLE
        db.collection("offers").document(offerId).set(offer)
            .addOnSuccessListener {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this, "Offer published successfully", Toast.LENGTH_SHORT).show()
                clearForm()
            }
            .addOnFailureListener {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this, "Failed to publish offer", Toast.LENGTH_SHORT).show()
            }
    }

    private fun deleteOffer(offer: Offer) {
        offer.id?.let { id ->
            db.collection("offers").document(id).delete()
                .addOnSuccessListener {
                    Toast.makeText(this, "Offer removed", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun clearForm() {
        binding.etOfferTitle.setText("")
        binding.etDiscountPercent.setText("")
        binding.etOfferImageUrl.setText("")
        binding.autoCompleteItems.setText("")
        selectedItem = null
        selectedImageUri = null
    }
}
