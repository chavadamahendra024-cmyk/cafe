package com.example.cafeapp.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class DeliveryPartner(
    val partnerId: String? = null,
    val name: String? = null,
    val phoneNumber: String? = null,
    val vehicleNumber: String? = null,
    var isAvailable: Boolean = true
) : Parcelable