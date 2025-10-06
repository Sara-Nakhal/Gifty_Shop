package com.app.giftyshop.util

import com.app.giftyshop.data.Order
import com.app.giftyshop.data.OrderItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

object OrdersRepo {
    private val db: DatabaseReference = FirebaseDatabase.getInstance().reference
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    val items: MutableList<Order> = mutableListOf()
    private var listener: ValueEventListener? = null

    fun startListening(onChange: () -> Unit, onError: (DatabaseError) -> Unit = {}) {
        val uid = auth.currentUser?.uid ?: return
        stop()

        listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                items.clear()

                for (orderSnap in snapshot.children) {
                    try {
                        val id = orderSnap.child("id").getValue(String::class.java) ?: continue
                        val total = orderSnap.child("total").getValue(Double::class.java) ?: 0.0
                        val createdAt = orderSnap.child("createdAt").getValue(Long::class.java) ?: 0L

                        val its = mutableListOf<OrderItem>()
                        val itemsSnap = orderSnap.child("items")
                        for (itSnap in itemsSnap.children) {
                            val iid = itSnap.child("id").getValue(String::class.java) ?: ""
                            val name = itSnap.child("name").getValue(String::class.java) ?: ""
                            val price = itSnap.child("price").getValue(Double::class.java) ?: 0.0
                            val qty = (itSnap.child("qty").getValue(Long::class.java) ?: 0L).toInt()
                            val imageRes = (itSnap.child("imageRes").getValue(Long::class.java) ?: 0L).toInt()

                            its.add(OrderItem(iid, name, price, qty, imageRes))
                        }

                        items.add(Order(id, total, createdAt, its))
                    } catch (_: Exception) {
                        // ignore malformed row
                    }
                }

                items.sortByDescending { it.createdAt }
                onChange()
            }

            override fun onCancelled(error: DatabaseError) {
                onError(error)
            }
        }

        db.child("orders").child(uid).addValueEventListener(listener!!)
    }

    fun stop() {
        val uid = auth.currentUser?.uid ?: return
        listener?.let { db.child("orders").child(uid).removeEventListener(it) }
        listener = null
    }
}
