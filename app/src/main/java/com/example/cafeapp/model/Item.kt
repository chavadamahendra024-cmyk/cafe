package com.example.cafeapp.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Item(
    val id: String? = null,
    val name: String? = null,
    val price: Double? = null,
    val description: String? = null,
    val image: String? = null,
    val category: String? = null
) : Parcelable