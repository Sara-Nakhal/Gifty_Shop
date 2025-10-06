package com.app.giftyshop.ui.orders

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.app.giftyshop.data.OrderItem
import com.app.giftyshop.databinding.RowOrderItemBinding

class OrderItemsAdapter(private val items: List<OrderItem>)
    : RecyclerView.Adapter<OrderItemsAdapter.VH>() {

    inner class VH(val b: RowOrderItemBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val inf = LayoutInflater.from(parent.context)
        return VH(RowOrderItemBinding.inflate(inf, parent, false))
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val it = items[position]
        holder.b.tvName.text  = it.name
        holder.b.tvQty.text   = it.qty.toString()
        holder.b.tvPrice.text = "%.2f".format(it.price)
        if (it.imageRes != 0) holder.b.ivPhoto.setImageResource(it.imageRes)
    }

    override fun getItemCount(): Int = items.size
}
