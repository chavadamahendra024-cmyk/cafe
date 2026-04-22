package com.example.cafeapp.user.checkout

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.cafeapp.R
import com.example.cafeapp.databinding.ActivityCheckoutBinding
import com.example.cafeapp.model.CartItem
import com.example.cafeapp.model.Order
import com.example.cafeapp.model.User
import com.example.cafeapp.user.bill.BillActivity
import com.example.cafeapp.utils.Constants
import com.example.cafeapp.utils.ThemeHelper
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Locale

class CheckoutActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCheckoutBinding
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private var cartItems = mutableListOf<CartItem>()
    private var totalAmount = 0.0
    private var userData: User? = null

    private val UPI_PAYMENT = 123
    private var dynamicUpiId = "8511073190@upi" // Default
    private var dynamicContact = ""
    private val MERCHANT_NAME = "Cafe App"

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeHelper.applyTheme(this)
        super.onCreate(savedInstanceState)
        binding = ActivityCheckoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        setupOrderTypeSelection()
        setupPaymentSelection()
        fetchStoreSettings()
        fetchUserData()
        fetchCartItems()

        binding.btnPlaceOrder.setOnClickListener {
            validateAndProceed()
        }
    }

    private fun fetchStoreSettings() {
        db.collection("settings").document("store_info").get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    dynamicUpiId = document.getString("upiId") ?: dynamicUpiId
                    dynamicContact = document.getString("contactNumber") ?: ""
                }
            }
    }

    private fun setupOrderTypeSelection() {
        binding.toggleOrderType.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                when (checkedId) {
                    R.id.btnDineIn -> {
                        binding.layoutTableNumber.visibility = View.VISIBLE
                        binding.layoutAddress.visibility = View.GONE
                    }
                    R.id.btnTakeaway -> {
                        binding.layoutTableNumber.visibility = View.GONE
                        binding.layoutAddress.visibility = View.GONE
                    }
                    R.id.btnDelivery -> {
                        binding.layoutTableNumber.visibility = View.GONE
                        binding.layoutAddress.visibility = View.VISIBLE
                    }
                }
            }
        }
        binding.toggleOrderType.check(R.id.btnDineIn)
    }

    private fun setupPaymentSelection() {
        binding.togglePayment.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                if (checkedId == R.id.btnOnline) {
                    binding.layoutUpiId.visibility = View.VISIBLE
                } else {
                    binding.layoutUpiId.visibility = View.GONE
                }
            }
        }
        binding.togglePayment.check(R.id.btnCash)
    }

    private fun fetchUserData() {
        val userId = auth.currentUser?.uid ?: return
        db.collection(Constants.USERS_COLLECTION).document(userId).get()
            .addOnSuccessListener { document ->
                userData = document.toObject(User::class.java)
                binding.etPhone.setText(userData?.phone ?: "")
                binding.etAddress.setText(userData?.address ?: "")
            }
    }

    private fun fetchCartItems() {
        val userId = auth.currentUser?.uid ?: return
        db.collection(Constants.USERS_COLLECTION).document(userId)
            .collection(Constants.CART_COLLECTION).get()
            .addOnSuccessListener { querySnapshot ->
                cartItems = querySnapshot.toObjects(CartItem::class.java).toMutableList()
                calculateTotal()
            }
    }

    private fun calculateTotal() {
        totalAmount = 0.0
        for (item in cartItems) {
            totalAmount += (item.itemPrice ?: 0.0) * item.quantity
        }
        binding.btnPlaceOrder.text = "PLACE ORDER (₹${String.format("%.2f", totalAmount)})"
    }

    private fun validateAndProceed() {
        val phone = binding.etPhone.text.toString().trim()
        if (phone.isEmpty()) {
            Toast.makeText(this, "Please enter phone number", Toast.LENGTH_SHORT).show()
            return
        }

        val orderType = when (binding.toggleOrderType.checkedButtonId) {
            R.id.btnDineIn -> "Dine-in"
            R.id.btnTakeaway -> "Takeaway"
            else -> "Home Delivery"
        }

        if (orderType == "Dine-in" && binding.etTableNumber.text.isNullOrBlank()) {
            Toast.makeText(this, "Please enter table number", Toast.LENGTH_SHORT).show()
            return
        }

        if (orderType == "Home Delivery" && binding.etAddress.text.isNullOrBlank()) {
            Toast.makeText(this, "Please enter delivery address", Toast.LENGTH_SHORT).show()
            return
        }

        val paymentType = if (binding.togglePayment.checkedButtonId == R.id.btnOnline) "Online" else "COD"

        if (paymentType == "Online") {
            val userUpi = binding.etUserUpiId.text.toString().trim()
            if (userUpi.isEmpty()) {
                Toast.makeText(this, "Please enter your UPI ID for refund purposes", Toast.LENGTH_SHORT).show()
                return
            }
            payWithUpi(totalAmount.toString(), dynamicUpiId, MERCHANT_NAME, "Cafe Order Payment")
        } else {
            placeOrder(paymentType, orderType)
        }
    }

    private fun payWithUpi(amount: String, upiId: String, name: String, note: String) {
        val uri = Uri.parse("upi://pay").buildUpon()
            .appendQueryParameter("pa", upiId)
            .appendQueryParameter("pn", name)
            .appendQueryParameter("tn", note)
            .appendQueryParameter("am", amount)
            .appendQueryParameter("cu", "INR")
            .build()

        val upiPayIntent = Intent(Intent.ACTION_VIEW)
        upiPayIntent.data = uri
        val chooser = Intent.createChooser(upiPayIntent, "Pay with")
        try {
            startActivityForResult(chooser, UPI_PAYMENT)
        } catch (e: Exception) {
            Toast.makeText(this, "No UPI app found", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == UPI_PAYMENT) {
            if (data != null) {
                val response = data.getStringExtra("response")
                if (response != null) {
                    val status = getUpiStatus(response)
                    if (status == "SUCCESS") {
                        val orderType = when (binding.toggleOrderType.checkedButtonId) {
                            R.id.btnDineIn -> "Dine-in"
                            R.id.btnTakeaway -> "Takeaway"
                            else -> "Home Delivery"
                        }
                        placeOrder("Online", orderType)
                    } else if (status == "FAILURE") {
                        Toast.makeText(this, "Payment Failed", Toast.LENGTH_SHORT).show()
                    } else {
                        // For cases like "SUBMITTED" or if parsing failed, fallback to manual confirmation
                        showPaymentConfirmationDialog()
                    }
                } else {
                    // No response string, fallback to manual confirmation
                    showPaymentConfirmationDialog()
                }
            } else {
                // User backed out without choosing an app or app crashed
                Toast.makeText(this, "Payment Cancelled", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun getUpiStatus(response: String): String {
        val splitResponse = response.split("&")
        for (s in splitResponse) {
            val keyValue = s.split("=")
            if (keyValue.size >= 2 && keyValue[0].equals("Status", ignoreCase = true)) {
                return keyValue[1].uppercase(Locale.getDefault())
            }
        }
        return "UNKNOWN"
    }

    private fun showPaymentConfirmationDialog() {
        AlertDialog.Builder(this)
            .setTitle("Confirm Payment")
            .setMessage("Did you successfully complete the payment in the UPI app?")
            .setPositiveButton("Yes, Paid") { _, _ ->
                val orderType = when (binding.toggleOrderType.checkedButtonId) {
                    R.id.btnDineIn -> "Dine-in"
                    R.id.btnTakeaway -> "Takeaway"
                    else -> "Home Delivery"
                }
                placeOrder("Online", orderType)
            }
            .setNegativeButton("No, Try Again") { dialog, _ ->
                dialog.dismiss()
                Toast.makeText(this, "Payment not confirmed. Please try again.", Toast.LENGTH_LONG).show()
            }
            .setCancelable(false)
            .show()
    }

    private fun placeOrder(paymentType: String, orderType: String) {
        // Show progress state on button
        binding.btnPlaceOrder.isEnabled = false
        binding.btnPlaceOrder.text = "Placing Order..."

        val userId = auth.currentUser?.uid ?: return
        val orderId = db.collection(Constants.ORDERS_COLLECTION).document().id
        val tableNum = if (orderType == "Dine-in") binding.etTableNumber.text.toString() else null
        val addressStr = if (orderType == "Home Delivery") binding.etAddress.text.toString() else "N/A"
        val phoneStr = binding.etPhone.text.toString().trim()
        val userUpi = if (paymentType == "Online") binding.etUserUpiId.text.toString().trim() else null

        val order = Order(
            orderId = orderId,
            userId = userId,
            userName = userData?.name,
            userPhone = phoneStr,
            userAddress = addressStr,
            items = cartItems,
            totalPrice = totalAmount,
            status = Constants.STATUS_NOT_SERVED,
            paymentType = paymentType,
            userUpiId = userUpi,
            timestamp = System.currentTimeMillis(),
            orderType = orderType,
            tableNumber = tableNum
        )

        db.collection(Constants.ORDERS_COLLECTION).document(orderId)
            .set(order)
            .addOnSuccessListener {
                clearCartAndFinish(userId, orderId)
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to place order", Toast.LENGTH_SHORT).show()
                binding.btnPlaceOrder.isEnabled = true
                calculateTotal() // Reset button text
            }
    }

    private fun clearCartAndFinish(userId: String, orderId: String) {
        val batch = db.batch()
        for (item in cartItems) {
            val ref = db.collection(Constants.USERS_COLLECTION).document(userId)
                .collection(Constants.CART_COLLECTION).document(item.itemId!!)
            batch.delete(ref)
        }

        batch.commit().addOnSuccessListener {
            Toast.makeText(this, "Order placed successfully!", Toast.LENGTH_LONG).show()
            val intent = Intent(this, BillActivity::class.java)
            intent.putExtra(Constants.EXTRA_ORDER_ID, orderId)
            startActivity(intent)
            finish()
        }
        .addOnFailureListener {
            // Even if cart clear fails, order is placed, so we proceed
            val intent = Intent(this, BillActivity::class.java)
            intent.putExtra(Constants.EXTRA_ORDER_ID, orderId)
            startActivity(intent)
            finish()
        }
    }
}
