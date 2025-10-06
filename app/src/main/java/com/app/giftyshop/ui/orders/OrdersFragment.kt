package com.app.giftyshop.ui.orders

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.navigation.fragment.findNavController   // << المهم
import com.app.giftyshop.R
import com.app.giftyshop.databinding.FragmentOrdersBinding
import com.app.giftyshop.util.OrdersRepo

class OrdersFragment : Fragment() {

    private var _b: FragmentOrdersBinding? = null
    private val b get() = _b!!
    private lateinit var adapter: OrdersAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _b = FragmentOrdersBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = OrdersAdapter(OrdersRepo.items) { order ->
            val args = Bundle().apply { putString("orderId", order.id) }
            findNavController().navigate(R.id.orderDetailsFragment, args)
        }

        b.rvOrders.layoutManager = LinearLayoutManager(requireContext())
        b.rvOrders.setHasFixedSize(true)
        b.rvOrders.adapter = adapter

        b.tvEmpty.visibility = if (OrdersRepo.items.isEmpty()) View.VISIBLE else View.GONE

        OrdersRepo.startListening(
            onChange = {
                if (_b == null || !isAdded) return@startListening
                adapter.notifyDataSetChanged()
                b.tvEmpty.visibility =
                    if (OrdersRepo.items.isEmpty()) View.VISIBLE else View.GONE
            },
            onError = {
                if (_b == null || !isAdded) return@startListening
                b.tvEmpty.visibility = View.VISIBLE
            }
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        OrdersRepo.stop()
        _b = null
    }
}
