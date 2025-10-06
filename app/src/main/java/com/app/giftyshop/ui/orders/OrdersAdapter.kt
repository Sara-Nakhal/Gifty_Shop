package com.app.giftyshop.ui.orders

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.app.giftyshop.data.Order
import com.app.giftyshop.databinding.RowOrderBinding
import java.text.SimpleDateFormat
import java.util.*

class OrdersAdapter(
    private val items: List<Order>,
    private val onClick: (Order) -> Unit = {}
) : RecyclerView.Adapter<OrdersAdapter.VH>() {

    private val df = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault())

    private fun prettyOrderName(order: Order): String {
        val f = SimpleDateFormat("yyMMdd-HHmm", Locale.getDefault())
        return "طلب #${f.format(Date(order.createdAt))}"
    }


    inner class VH(val b: RowOrderBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val inf = LayoutInflater.from(parent.context)
        val b = RowOrderBinding.inflate(inf, parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val order = items[position]

        holder.b.tvOrderId.text = prettyOrderName(order)
        holder.b.tvTotal.text  = "الإجمالي: %.2f شيكل".format(order.total)
        holder.b.tvDate.text   = df.format(Date(order.createdAt))

        holder.itemView.setOnClickListener { onClick(order) }
    }

    override fun getItemCount(): Int = items.size
}
