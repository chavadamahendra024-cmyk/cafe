package com.example.cafeapp.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class CartItem(
    val itemId: String? = null,
    val itemName: String? = null,
    val itemPrice: Double? = null,
    val itemImage: String? = null,
    var quantity: Int = 1
) : Parcelable