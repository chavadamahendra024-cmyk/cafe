package com.example.cafeapp.user.details

import android.content.Intent
import android.graphics.Paint
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.cafeapp.databinding.ActivityItemDetailBinding
import com.example.cafeapp.model.CartItem
import com.example.cafeapp.model.Item
import com.example.cafeapp.user.cart.CartActivity
import com.example.cafeapp.utils.Constants
import com.example.cafeapp.utils.ThemeHelper
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Locale

class ItemDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityItemDetailBinding
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private var discountedPrice: Double? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeHelper.applyTheme(this)
        super.onCreate(savedInstanceState)
        binding = ActivityItemDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        val item = intent.getParcelableExtra<Item>(Constants.EXTRA_ITEM)
        val discountPercent = intent.getIntExtra("EXTRA_DISCOUNT", 0)

        if (item != null) {
            if (discountPercent > 0) {
                val original = item.price ?: 0.0
                discountedPrice = original - (original * discountPercent / 100)
            }
            
            displayItemDetails(item, discountPercent)
            
            binding.btnAddToCart.setOnClickListener {
                addToCart(item)
            }
        }
    }

    private fun displayItemDetails(item: Item, discount: Int) {
        binding.tvItemName.text = item.name
        binding.tvItemCategory.text = "Category: ${item.category}"
        binding.tvItemDescription.text = item.description
        
        if (discount > 0 && discountedPrice != null) {
            // Only show Offer Price as requested
            binding.tvItemPrice.text = String.format(Locale.getDefault(), "Offer Price: ₹%.2f", discountedPrice)
            binding.tvOriginalPrice.visibility = View.GONE
            
            Toast.makeText(this, "Special $discount% Discount Applied!", Toast.LENGTH_SHORT).show()
        } else {
            binding.tvItemPrice.text = String.format(Locale.getDefault(), "Price: ₹%.2f", item.price)
            binding.tvOriginalPrice.visibility = View.GONE
        }
        
        Glide.with(this)
            .load(item.image)
            .into(binding.ivItemImage)
    }

    private fun addToCart(item: Item) {
        val userId = auth.currentUser?.uid ?: return
        val finalPrice = discountedPrice ?: item.price ?: 0.0
        
        val cartItem = CartItem(item.id, item.name, finalPrice, item.image, 1)
        
        db.collection(Constants.USERS_COLLECTION).document(userId)
            .collection(Constants.CART_COLLECTION).document(item.id!!)
            .set(cartItem)
            .addOnSuccessListener {
                Toast.makeText(this, "Added to cart at offer price!", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, CartActivity::class.java))
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to add to cart", Toast.LENGTH_SHORT).show()
            }
    }
}
