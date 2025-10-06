package com.app.giftyshop.util

import com.app.giftyshop.data.CartItem
import com.app.giftyshop.data.Product

object CartRepo {
    val items: MutableList<CartItem> = mutableListOf()

    fun add(p: Product) {
        val i = items.indexOfFirst { it.id == p.id }
        if (i >= 0) {
            val cur = items[i]
            items[i] = cur.copy(qty = cur.qty + 1)
        } else {
            items.add(
                CartItem(
                    id = p.id,
                    name = p.name,
                    price = p.price,
                    imageRes = p.imageRes,
                    qty = 1
                )
            )
        }
    }

    fun increment(pos: Int) {
        val it = items[pos]
        items[pos] = it.copy(qty = it.qty + 1)
    }

    fun decrement(pos: Int) {
        val it = items[pos]
        if (it.qty > 1) {
            items[pos] = it.copy(qty = it.qty - 1)
        } else {
            items.removeAt(pos)
        }
    }

    fun removeAt(pos: Int) {
        items.removeAt(pos)
    }

    fun total(): Double = items.sumOf { it.price * it.qty }

    fun clear() = items.clear()
}
