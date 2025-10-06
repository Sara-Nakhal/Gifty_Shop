package com.app.giftyshop.util

import com.app.giftyshop.R
import com.app.giftyshop.data.Product

object ProductRepo {

    val all: List<Product> = listOf(
        Product(id = "1", name = "بوكس شوكولاتة", price = 30.00, imageRes = R.drawable.choc_box),
        Product(id = "2", name = "باقة ورد",      price = 19.99, imageRes = R.drawable.flowers),
        Product(id = "3", name = "سماعات لاسلكية",   price = 49.99, imageRes = R.drawable.headset),
        Product(id = "4", name = "بوكس عطور",   price = 50.00, imageRes = R.drawable.perfume_box),
        Product(id = "5", name = "هودي",          price = 29.99, imageRes = R.drawable.hoodie),
        Product(id = "6", name = "مج حراري",          price = 10.50, imageRes = R.drawable.mug)
    )

    fun byNames(names: Collection<String>) = all.filter { it.name in names }

    fun byIds(ids: Collection<String>) = all.filter { it.id in ids }
}
