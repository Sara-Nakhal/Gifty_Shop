package com.app.giftyshop.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.app.giftyshop.R
import com.app.giftyshop.data.Product
import com.app.giftyshop.databinding.GiftyhomeBinding
import com.app.giftyshop.ui.details.DetailsFragment
import com.app.giftyshop.util.CartRepo
import com.app.giftyshop.util.WishRepo
import com.app.giftyshop.util.ProductRepo

class HomeFragment : Fragment() {

    private var _b: GiftyhomeBinding? = null
    private val b get() = _b!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _b = GiftyhomeBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val items: List<Product> = ProductRepo.all.toList()

        val adapter = ProductAdapter().apply {
            submit(items)

            onAddCart = { p ->
                CartRepo.add(p)
            }

            onAddFav = { p ->
                WishRepo.add(p)
            }

            onOpenDetails = { p ->
                val args = bundleOf(
                    DetailsFragment.ARG_LABEL to p.name,
                    DetailsFragment.ARG_PRICE to p.price.toString(),
                    DetailsFragment.ARG_DESC  to "هذا المنتج هو ${p.name}",
                    DetailsFragment.ARG_PHOTO to p.imageRes,
                    DetailsFragment.ARG_LAT   to 31.501,
                    DetailsFragment.ARG_LNG   to 34.466
                )
                findNavController().navigate(R.id.action_home_to_details, args)
            }
        }

        b.rvProducts.layoutManager = LinearLayoutManager(requireContext())
        b.rvProducts.adapter = adapter

        b.btnGoCart.setOnClickListener { findNavController().navigate(R.id.action_home_to_cart) }
        b.btnGoFav.setOnClickListener  { findNavController().navigate(R.id.action_home_to_favorites) }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }
}
