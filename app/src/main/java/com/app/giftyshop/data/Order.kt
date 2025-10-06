package com.app.giftyshop.data

data class Order(
    val id: String = "",
    val total: Double = 0.0,
    val createdAt: Long = 0L,
    val items: List<OrderItem> = emptyList()
)
