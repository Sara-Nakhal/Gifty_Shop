package com.app.giftyshop.ui.orders

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.app.giftyshop.databinding.FragmentOrderDetailsBinding
import com.app.giftyshop.util.OrdersRepo
import java.text.SimpleDateFormat
import java.util.*

class OrderDetailsFragment : Fragment() {

    private var _b: FragmentOrderDetailsBinding? = null
    private val b get() = _b!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _b = FragmentOrderDetailsBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val orderId = requireArguments().getString("orderId") ?: return
        val order = OrdersRepo.items.firstOrNull { it.id == orderId } ?: return

        val df = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault())

        b.tvOrderId.text = order.id
        b.tvTotal.text   = "الإجمالي: %.2f شيكل".format(order.total)
        b.tvDate.text    = df.format(Date(order.createdAt))

        b.rvItems.layoutManager = LinearLayoutManager(requireContext())
        b.rvItems.adapter = OrderItemsAdapter(order.items)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }
}
