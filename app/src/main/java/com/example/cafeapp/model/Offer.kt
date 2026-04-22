package com.example.cafeapp.model

data class Offer(
    var id: String? = null,
    val title: String? = null,
    val imageUrl: String? = null,
    val description: String? = null,
    val discountCode: String? = null,
    val discountPercentage: Int = 0,
    val isCombo: Boolean = false,
    val itemIds: List<String> = emptyList(),
    val originalPrice: Double = 0.0,
    val offerPrice: Double = 0.0
)
