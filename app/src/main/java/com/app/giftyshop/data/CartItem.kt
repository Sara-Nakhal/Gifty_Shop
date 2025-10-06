package com.app.giftyshop.data

data class CartItem(
    val id: String,
    val name: String,
    val price: Double,
    val imageRes: Int,
    val qty: Int
)
