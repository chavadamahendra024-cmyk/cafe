package com.example.cafeapp.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Order(
    val orderId: String? = null,
    val userId: String? = null,
    val userName: String? = null,
    val userPhone: String? = null,
    val userAddress: String? = null,
    val items: List<CartItem>? = null,
    val totalPrice: Double? = null,
    var status: String = "Not Served",
    val paymentType: String? = null,
    val paymentId: String? = null, // Added for tracking online payments/refunds
    val userUpiId: String? = null, // Added for refund processing
    val timestamp: Long? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    var deliveryPartnerId: String? = null,
    var deliveryPartnerName: String? = null,
    var deliveryPartnerPhone: String? = null,
    val orderType: String = "Dine-in", // Dine-in, Takeaway, Home Delivery
    val tableNumber: String? = null,
    val scheduledTime: String? = null
) : Parcelable
