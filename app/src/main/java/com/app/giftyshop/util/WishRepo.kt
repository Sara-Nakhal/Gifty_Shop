package com.app.giftyshop.util

import com.app.giftyshop.data.Product

object WishRepo {
    private val _items = mutableListOf<Product>()
    val items: List<Product> get() = _items

    fun add(p: Product) {
        if (_items.none { it.name == p.name }) _items += p
    }

    fun removeAt(pos: Int) {
        if (pos in _items.indices) _items.removeAt(pos)
    }

    fun clear() = _items.clear()
}
