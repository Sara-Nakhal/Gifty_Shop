package com.app.giftyshop.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.app.giftyshop.data.Product
import com.app.giftyshop.databinding.RowProductBinding

class ProductAdapter : RecyclerView.Adapter<ProductAdapter.VH>() {

    var items: List<Product> = emptyList()

    var onAddCart: (Product) -> Unit = {}
    var onAddFav:  (Product) -> Unit = {}

    var onOpenDetails: (Product) -> Unit = {}

    inner class VH(val b: RowProductBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = RowProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val p = items[position]
        with(holder.b) {
            tvName.text = p.name
            tvPrice.text = p.price.toString()
            ivImage.setImageResource(p.imageRes)

            btnAddCart.setOnClickListener { onAddCart(p) }
            btnAddFav.setOnClickListener  { onAddFav(p)  }

            root.setOnClickListener { onOpenDetails(p) }
        }
    }

    override fun getItemCount(): Int = items.size

    fun submit(list: List<Product>) {
        items = list
        notifyDataSetChanged()
    }
}
