package com.example.cafeapp.admin

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cafeapp.databinding.ActivityAllItemsBinding
import com.example.cafeapp.model.Item
import com.example.cafeapp.utils.Constants
import com.google.firebase.firestore.FirebaseFirestore

class AllItemsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAllItemsBinding
    private lateinit var adapter: AllItemsAdapter
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAllItemsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        fetchItems()
    }

    private fun setupRecyclerView() {
        adapter = AllItemsAdapter(emptyList(), { item ->
            // Edit Click
            val intent = Intent(this, AddItemActivity::class.java)
            intent.putExtra(Constants.EXTRA_ITEM, item)
            startActivity(intent)
        }, { item ->
            // Delete Click
            showDeleteDialog(item)
        })
        binding.rvAllItems.layoutManager = LinearLayoutManager(this)
        binding.rvAllItems.adapter = adapter
    }

    private fun fetchItems() {
        db.collection(Constants.ITEMS_COLLECTION)
            .addSnapshotListener { value, error ->
                if (error != null) {
                    Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }
                val items = value?.toObjects(Item::class.java) ?: emptyList()
                adapter.updateList(items)
            }
    }

    private fun showDeleteDialog(item: Item) {
        AlertDialog.Builder(this)
            .setTitle("Delete Item")
            .setMessage("Are you sure you want to delete ${item.name}?")
            .setPositiveButton("Delete") { _, _ ->
                deleteItem(item)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteItem(item: Item) {
        if (item.id != null) {
            db.collection(Constants.ITEMS_COLLECTION).document(item.id)
                .delete()
                .addOnSuccessListener {
                    Toast.makeText(this, "Item deleted", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Failed to delete", Toast.LENGTH_SHORT).show()
                }
        }
    }
}