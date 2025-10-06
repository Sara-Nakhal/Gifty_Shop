package com.app.giftyshop.ui.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.app.giftyshop.data.Product
import com.app.giftyshop.databinding.RowProductBinding

class FavAdapter(
    val items: MutableList<Product>,
    private val onRemove: (Int) -> Unit
) : RecyclerView.Adapter<FavAdapter.VH>() {

    inner class VH(val b: RowProductBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = RowProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(h: VH, position: Int) {
        val p = items[position]
        with(h.b) {
            tvName.text = p.name
            tvPrice.text = p.price.toString()
            ivImage.setImageResource(p.imageRes)

            btnAddCart.visibility = View.GONE
            btnAddFav.text = "إزالة"
            btnAddFav.setOnClickListener {
                val pos = h.bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    onRemove(pos)
                    notifyDataSetChanged()
                }
            }
        }
    }
}
