package com.app.giftyshop.data

data class OrderItem(
    val id: String = "",
    val name: String = "",
    val price: Double = 0.0,
    val qty: Int = 1,
    val imageRes: Int = 0
)
