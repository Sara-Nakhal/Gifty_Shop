package com.app.giftyshop.ui.details

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.app.giftyshop.R
import com.app.giftyshop.databinding.GiftydetailsBinding

class DetailsFragment : Fragment() {

    private var _b: GiftydetailsBinding? = null
    private val b get() = _b!!

    companion object {
        const val ARG_LAT = "lat"
        const val ARG_LNG = "lng"
        const val ARG_LABEL = "label"
        const val ARG_PRICE = "price"
        const val ARG_DESC = "desc"
        const val ARG_PHOTO = "photoRes"
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _b = GiftydetailsBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val name = arguments?.getString(ARG_LABEL) ?: getString(R.string.app_name)
        val price = arguments?.getString(ARG_PRICE) ?: "0.00"
        val desc = arguments?.getString(ARG_DESC) ?: "وصف مختصر للمنتج..."
        val lat = arguments?.getDouble(ARG_LAT) ?: 31.501
        val lng = arguments?.getDouble(ARG_LNG) ?: 34.466
        val photoRes = arguments?.getInt(ARG_PHOTO) ?: R.drawable.logo

        b.tvName.text = name
        b.tvPrice.text = "السعر: $price ₪"
        b.tvDesc.text = desc
        b.ivPhoto.setImageResource(photoRes)

        b.btnOpenMap.setOnClickListener {
            openInMaps(lat, lng, name)
        }
    }

    private fun openInMaps(lat: Double, lng: Double, label: String) {
        val navUri = Uri.parse("google.navigation:q=$lat,$lng&mode=d")
        val navIntent = Intent(Intent.ACTION_VIEW, navUri).apply {
            setPackage("com.google.android.apps.maps")
        }
        try {
            startActivity(navIntent)
            return
        } catch (_: ActivityNotFoundException) {}

        val geoUri = Uri.parse("geo:$lat,$lng?q=$lat,$lng(${Uri.encode(label)})")
        val geoIntent = Intent(Intent.ACTION_VIEW, geoUri)
        try {
            startActivity(geoIntent)
            return
        } catch (_: ActivityNotFoundException) {  }

        val webUri = Uri.parse("https://maps.google.com/?q=$lat,$lng")
        startActivity(Intent(Intent.ACTION_VIEW, webUri))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }
}
