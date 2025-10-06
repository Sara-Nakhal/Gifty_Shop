package com.app.giftyshop.ui.cart

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.app.giftyshop.data.CartItem
import com.app.giftyshop.databinding.RowCartBinding

class CartAdapter(
    val items: MutableList<CartItem>,
    private val onPlus:   (Int) -> Unit,
    private val onMinus:  (Int) -> Unit,
    private val onRemove: (Int) -> Unit
) : RecyclerView.Adapter<CartAdapter.VH>() {

    inner class VH(val b: RowCartBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = RowCartBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(h: VH, position: Int) {
        val it = items[position]
        with(h.b) {
            tvName.text = it.name
            tvPrice.text = it.price.toString()
            tvQty.text = it.qty.toString()
            ivPhoto.setImageResource(it.imageRes)

            btnPlus.setOnClickListener {
                val pos = h.bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    onPlus(pos)
                    notifyItemChanged(pos)
                }
            }
            btnMinus.setOnClickListener {
                val pos = h.bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    onMinus(pos)
                    notifyDataSetChanged()
                }
            }
            btnRemove.setOnClickListener {
                val pos = h.bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    onRemove(pos)
                    notifyDataSetChanged()
                }
            }
        }
    }
}
