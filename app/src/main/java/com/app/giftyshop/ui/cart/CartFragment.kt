package com.app.giftyshop.ui.cart

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.app.giftyshop.R
import com.app.giftyshop.databinding.GiftycartBinding
import com.app.giftyshop.ui.cart.CartAdapter
import com.app.giftyshop.util.CartRepo

class CartFragment : Fragment() {

    private var _b: GiftycartBinding? = null
    private val b get() = _b!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _b = GiftycartBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = CartAdapter(
            items = CartRepo.items,
            onPlus = { pos ->
                CartRepo.increment(pos)
                b.rvCart.adapter?.notifyItemChanged(pos)
                updateTotal()
            },
            onMinus = { pos ->
                val before = CartRepo.items.size
                CartRepo.decrement(pos)
                val after = CartRepo.items.size
                if (after == before) {
                    b.rvCart.adapter?.notifyItemChanged(pos)
                } else {
                    b.rvCart.adapter?.notifyItemRemoved(pos)
                }
                updateTotal()
            },
            onRemove = { pos ->
                CartRepo.removeAt(pos)
                b.rvCart.adapter?.notifyItemRemoved(pos)
                updateTotal()
            }
        )

        b.rvCart.layoutManager = LinearLayoutManager(requireContext())
        b.rvCart.adapter = adapter

        b.btnCheckout.setOnClickListener {
            if (CartRepo.items.isEmpty()) return@setOnClickListener
            findNavController().navigate(R.id.checkoutFragment)
        }

        updateTotal()
    }

    override fun onResume() {
        super.onResume()
        b.rvCart.adapter?.notifyDataSetChanged()
        updateTotal()
    }

    private fun updateTotal() {
        val total = CartRepo.total()
        b.tvTotal.text = "%.2f شيكل".format(total)
        val enabled = total > 0.0
        b.btnCheckout.isEnabled = enabled
        b.btnCheckout.alpha = if (enabled) 1f else 0.5f
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }
}
