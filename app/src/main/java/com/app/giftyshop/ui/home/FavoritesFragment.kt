package com.app.giftyshop.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.app.giftyshop.data.Product
import com.app.giftyshop.databinding.GiftyfavsBinding
import com.app.giftyshop.util.WishRepo

class FavoritesFragment : Fragment() {

    private var _b: GiftyfavsBinding? = null
    private val b get() = _b!!

    private val items = mutableListOf<Product>()
    private lateinit var adapter: FavAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _b = GiftyfavsBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        items.clear()
        items.addAll(WishRepo.items)

        adapter = FavAdapter(items) { pos ->
            WishRepo.removeAt(pos)
            items.removeAt(pos)
            Toast.makeText(requireContext(), "تمت الإزالة من المفضلة", Toast.LENGTH_SHORT).show()
        }

        b.rvFavs.layoutManager = LinearLayoutManager(requireContext())
        b.rvFavs.adapter = adapter
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }
}
