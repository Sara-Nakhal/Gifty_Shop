package com.app.giftyshop.ui.checkout

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.app.giftyshop.R
import com.app.giftyshop.databinding.FragmentCheckoutBinding
import com.app.giftyshop.util.CartRepo
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class CheckoutFragment : Fragment() {

    private var _b: FragmentCheckoutBinding? = null
    private val b get() = _b!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _b = FragmentCheckoutBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        updateTotal()

        b.btnConfirm.setOnClickListener {
            if (CartRepo.items.isEmpty()) {
                Toast.makeText(requireContext(), "السلة فارغة", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            placeOrder()
        }
    }

    private fun updateTotal() {
        val total = CartRepo.items.sumOf { it.price * it.qty }
        b.tvTotal.text = "الإجمالي: %.2f شيكل".format(total)
    }

    private fun placeOrder() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val db = FirebaseDatabase.getInstance().reference
        val orderId = db.child("orders").child(uid).push().key ?: return

        val itemsMap = HashMap<String, Any>()
        CartRepo.items.forEach { p ->
            itemsMap[p.id] = mapOf(
                "id" to p.id,
                "name" to p.name,
                "price" to p.price,
                "qty" to p.qty,
                "imageRes" to p.imageRes
            )
        }

        val orderMap = mapOf(
            "id" to orderId,
            "total" to CartRepo.items.sumOf { it.price * it.qty },
            "createdAt" to System.currentTimeMillis(),
            "items" to itemsMap
        )

        b.btnConfirm.isEnabled = false
        db.child("orders").child(uid).child(orderId)
            .setValue(orderMap)
            .addOnCompleteListener { t ->
                b.btnConfirm.isEnabled = true
                if (t.isSuccessful) {
                    CartRepo.clear()
                    Toast.makeText(requireContext(), "تم إرسال الطلب", Toast.LENGTH_SHORT).show()
                    findNavController().navigate(R.id.ordersFragment)
                } else {
                    Toast.makeText(requireContext(), "فشل الإرسال", Toast.LENGTH_LONG).show()
                }
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }
}
