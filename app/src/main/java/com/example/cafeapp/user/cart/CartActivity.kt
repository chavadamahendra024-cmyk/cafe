package com.example.cafeapp.user.cart

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cafeapp.databinding.ActivityCartBinding
import com.example.cafeapp.model.CartItem
import com.example.cafeapp.user.checkout.CheckoutActivity
import com.example.cafeapp.utils.Constants
import com.example.cafeapp.utils.ThemeHelper
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class CartActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCartBinding
    private lateinit var adapter: CartAdapter
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private var cartList = mutableListOf<CartItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeHelper.applyTheme(this)
        super.onCreate(savedInstanceState)
        binding = ActivityCartBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        setupRecyclerView()
        fetchCartItems()

        binding.btnCheckout.setOnClickListener {
            if (cartList.isNotEmpty()) {
                val intent = Intent(this, CheckoutActivity::class.java)
                startActivity(intent)
            } else {
                Toast.makeText(this, "Your cart is empty", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupRecyclerView() {
        adapter = CartAdapter(cartList, { item, newQty ->
            updateQuantity(item, newQty)
        }, { item ->
            deleteItem(item)
        })
        binding.rvCartItems.layoutManager = LinearLayoutManager(this)
        binding.rvCartItems.adapter = adapter
    }

    private fun fetchCartItems() {
        val userId = auth.currentUser?.uid ?: return
        db.collection(Constants.USERS_COLLECTION).document(userId)
            .collection(Constants.CART_COLLECTION)
            .addSnapshotListener { value, error ->
                if (error != null) {
                    Toast.makeText(this, "Error fetching cart", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }
                
                cartList = value?.toObjects(CartItem::class.java)?.toMutableList() ?: mutableListOf()
                
                if (cartList.isEmpty()) {
                    binding.rvCartItems.visibility = View.GONE
                    binding.layoutBottom.visibility = View.GONE
                    binding.tvEmptyCart.visibility = View.VISIBLE
                } else {
                    binding.rvCartItems.visibility = View.VISIBLE
                    binding.layoutBottom.visibility = View.VISIBLE
                    binding.tvEmptyCart.visibility = View.GONE
                    adapter.updateList(cartList)
                    calculateTotal()
                }
            }
    }

    private fun calculateTotal() {
        var total = 0.0
        for (item in cartList) {
            total += (item.itemPrice ?: 0.0) * item.quantity
        }
        binding.tvTotalPrice.text = "₹${String.format("%.2f", total)}"
    }

    private fun updateQuantity(item: CartItem, newQty: Int) {
        val userId = auth.currentUser?.uid ?: return
        db.collection(Constants.USERS_COLLECTION).document(userId)
            .collection(Constants.CART_COLLECTION).document(item.itemId!!)
            .update("quantity", newQty)
    }

    private fun deleteItem(item: CartItem) {
        val userId = auth.currentUser?.uid ?: return
        db.collection(Constants.USERS_COLLECTION).document(userId)
            .collection(Constants.CART_COLLECTION).document(item.itemId!!)
            .delete()
    }
}
