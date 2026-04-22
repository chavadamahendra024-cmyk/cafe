package com.example.cafeapp.model

data class User(
    val uid: String? = null,
    val name: String? = null,
    val email: String? = null,
    val phone: String? = null,
    val address: String? = null,
    val profileImage: String? = null,
    val isAdmin: Boolean = false
)