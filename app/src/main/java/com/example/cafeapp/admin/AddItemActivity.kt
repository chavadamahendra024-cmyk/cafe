package com.example.cafeapp.admin

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.cafeapp.databinding.ActivityAddItemBinding
import com.example.cafeapp.model.Item
import com.example.cafeapp.utils.Constants
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.WriteBatch

class AddItemActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddItemBinding
    private val db = FirebaseFirestore.getInstance()
    private var existingItem: Item? = null
    
    private val categories = arrayOf("Breakfast", "Lunch", "Drinks", "Dinner", "Desserts", "Snacks")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddItemBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        setupCategoryDropdown()

        @Suppress("DEPRECATION")
        existingItem = intent.getParcelableExtra(Constants.EXTRA_ITEM)
        if (existingItem != null) {
            setupEditMode()
        }

        binding.btnSave.setOnClickListener {
            validateAndSave()
        }

        binding.btnPopulate.setOnClickListener {
            populateAllItems()
        }
    }

    private fun setupCategoryDropdown() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, categories)
        binding.autoCompleteCategory.setAdapter(adapter)
    }

    private fun setupEditMode() {
        binding.toolbar.title = "Update Item"
        binding.btnSave.text = "Update Item"
        
        binding.etItemName.setText(existingItem?.name)
        binding.etItemPrice.setText(existingItem?.price.toString())
        binding.etItemDescription.setText(existingItem?.description)
        binding.autoCompleteCategory.setText(existingItem?.category, false)
        binding.etImageUrl.setText(existingItem?.image)
    }

    private fun validateAndSave() {
        val name = binding.etItemName.text.toString().trim()
        val priceStr = binding.etItemPrice.text.toString().trim()
        val description = binding.etItemDescription.text.toString().trim()
        val category = binding.autoCompleteCategory.text.toString().trim()
        val imageUrl = binding.etImageUrl.text.toString().trim()

        if (name.isEmpty() || priceStr.isEmpty() || description.isEmpty() || category.isEmpty() || imageUrl.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        val price = priceStr.toDoubleOrNull() ?: 0.0
        val id = existingItem?.id ?: db.collection(Constants.ITEMS_COLLECTION).document().id
        
        binding.progressBar.visibility = View.VISIBLE
        binding.btnSave.isEnabled = false

        val item = Item(id, name, price, description, imageUrl, category)

        db.collection(Constants.ITEMS_COLLECTION).document(id)
            .set(item)
            .addOnSuccessListener {
                binding.progressBar.visibility = View.GONE
                binding.btnSave.isEnabled = true
                Toast.makeText(this, "Item saved successfully", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                binding.progressBar.visibility = View.GONE
                binding.btnSave.isEnabled = true
                Toast.makeText(this, "Error: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun populateAllItems() {
        binding.progressBar.visibility = View.VISIBLE
        binding.btnPopulate.isEnabled = false
        
        val batch: WriteBatch = db.batch()
        val collection = db.collection(Constants.ITEMS_COLLECTION)

        val items = listOf(
            // Breakfast
            Item(collection.document().id, "Classic Pancakes", 150.0, "Fluffy pancakes with maple syrup", "https://images.unsplash.com/photo-1567620905732-2d1ec7bb7445", "Breakfast"),
            Item(collection.document().id, "Veggie Omelette", 120.0, "Three eggs with fresh vegetables", "https://images.unsplash.com/photo-1510629954389-c1e0da47d414", "Breakfast"),
            Item(collection.document().id, "Avocado Toast", 180.0, "Sourdough bread with mashed avocado", "https://images.unsplash.com/photo-1525351484163-7529414344d8", "Breakfast"),
            Item(collection.document().id, "Fruit Bowl", 140.0, "Seasonal fresh fruits with honey", "https://images.unsplash.com/photo-1490474418585-ba9bad8fd0ea", "Breakfast"),
            Item(collection.document().id, "French Toast", 160.0, "Cinnamon infused toast with berries", "https://images.unsplash.com/photo-1484723091739-30a097e8f929", "Breakfast"),

            // Lunch
            Item(collection.document().id, "Grilled Chicken Wrap", 220.0, "Tortilla filled with chicken and salad", "https://images.unsplash.com/photo-1504674900247-0877df9cc836", "Lunch"),
            Item(collection.document().id, "Classic Burger", 190.0, "Beef patty with cheese and fries", "https://images.unsplash.com/photo-1568901346375-23c9450c58cd", "Lunch"),
            Item(collection.document().id, "Caesar Salad", 170.0, "Romaine lettuce with parmesan and croutons", "https://images.unsplash.com/photo-1550304943-4f24f54ddde9", "Lunch"),
            Item(collection.document().id, "Pasta Alfredo", 240.0, "Creamy white sauce pasta", "https://images.unsplash.com/photo-1645112481338-316269150031", "Lunch"),
            Item(collection.document().id, "Margherita Pizza", 210.0, "Fresh tomato sauce and mozzarella", "https://images.unsplash.com/photo-1574071318508-1cdbad80ad38", "Lunch"),

            // Drinks
            Item(collection.document().id, "Iced Latte", 90.0, "Freshly brewed coffee with cold milk", "https://images.unsplash.com/photo-1517701550927-30cf4bb1dba5", "Drinks"),
            Item(collection.document().id, "Mango Smoothie", 110.0, "Fresh mango blended with yogurt", "https://images.unsplash.com/photo-1623065422902-30a2d299bbe4", "Drinks"),
            Item(collection.document().id, "Hot Cappuccino", 100.0, "Traditional coffee with frothed milk", "https://images.unsplash.com/photo-1534778101976-62847782c213", "Drinks"),
            Item(collection.document().id, "Lemon Iced Tea", 80.0, "Refreshing tea with lemon and mint", "https://images.unsplash.com/photo-1556679343-c7306c1976bc", "Drinks"),
            Item(collection.document().id, "Hot Chocolate", 120.0, "Rich cocoa with whipped cream", "https://images.unsplash.com/photo-1544787210-2213d84ad960", "Drinks"),

            // Dinner
            Item(collection.document().id, "Steak with Mash", 350.0, "Grilled steak with creamy potatoes", "https://images.unsplash.com/photo-1546241072-48010ad28c2c", "Dinner"),
            Item(collection.document().id, "Fish and Chips", 280.0, "Crispy fried fish with tartare sauce", "https://images.unsplash.com/photo-1534080564607-c987524410d7", "Dinner"),
            Item(collection.document().id, "Vegetable Stir Fry", 200.0, "Wok tossed vegetables with tofu", "https://images.unsplash.com/photo-1512621776951-a57141f2eefd", "Dinner"),
            Item(collection.document().id, "Chicken Curry", 250.0, "Spicy curry served with rice", "https://images.unsplash.com/photo-1565557623262-b51c2513a641", "Dinner"),
            Item(collection.document().id, "Mushroom Risotto", 230.0, "Italian rice with wild mushrooms", "https://images.unsplash.com/photo-1476124369491-e7addf5db371", "Dinner"),

            // Desserts
            Item(collection.document().id, "Chocolate Lava Cake", 130.0, "Warm cake with molten center", "https://images.unsplash.com/photo-1624353365286-3f8d62adda51", "Desserts"),
            Item(collection.document().id, "New York Cheesecake", 160.0, "Creamy cake with berry compote", "https://images.unsplash.com/photo-1533134242443-d4fd215305ad", "Desserts"),
            Item(collection.document().id, "Apple Crumble", 120.0, "Baked apples with cinnamon topping", "https://images.unsplash.com/photo-1568571780765-9276ac8b75a2", "Desserts"),
            Item(collection.document().id, "Ice Cream Sundae", 95.0, "Three scoops with nuts and syrup", "https://images.unsplash.com/photo-1563805042-7684c019e1cb", "Desserts"),
            Item(collection.document().id, "Tiramisu", 150.0, "Classic Italian coffee dessert", "https://images.unsplash.com/photo-1571877227200-a0d98ea607e9", "Desserts"),

            // Snacks
            Item(collection.document().id, "French Fries", 80.0, "Crispy salted potato fries", "https://images.unsplash.com/photo-1573080496219-bb080dd4f877", "Snacks"),
            Item(collection.document().id, "Chicken Nuggets", 120.0, "Bite-sized breaded chicken", "https://images.unsplash.com/photo-1562967914-608f82629710", "Snacks"),
            Item(collection.document().id, "Nachos Supreme", 140.0, "Tortilla chips with cheese and salsa", "https://images.unsplash.com/photo-1513456852971-30c0b8199d4d", "Snacks"),
            Item(collection.document().id, "Garlic Bread", 90.0, "Toasted bread with garlic butter", "https://images.unsplash.com/photo-1573140247632-f8fd74997d5c", "Snacks"),
            Item(collection.document().id, "Onion Rings", 100.0, "Crispy fried golden onion rings", "https://images.unsplash.com/photo-1639024471283-03518883511d", "Snacks")
        )

        for (item in items) {
            batch.set(collection.document(item.id!!), item)
        }

        batch.commit()
            .addOnSuccessListener {
                binding.progressBar.visibility = View.GONE
                binding.btnPopulate.isEnabled = true
                Toast.makeText(this, "30 items added across all categories!", Toast.LENGTH_LONG).show()
                finish()
            }
            .addOnFailureListener {
                binding.progressBar.visibility = View.GONE
                binding.btnPopulate.isEnabled = true
                Toast.makeText(this, "Error: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
