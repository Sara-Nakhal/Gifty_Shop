package com.app.giftyshop

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import com.app.giftyshop.databinding.ActivityMainBinding
import com.google.android.material.appbar.MaterialToolbar
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val toolbar: MaterialToolbar = binding.topAppBar

        toolbar.menu.clear()
        toolbar.inflateMenu(R.menu.menu_home)

        toolbar.setOnMenuItemClickListener {
            when (it.itemId) {
                R.id.action_orders -> {
                    navController.navigate(R.id.ordersFragment)
                    true
                }
                R.id.action_logout -> {
                    FirebaseAuth.getInstance().signOut()
                    val opts = NavOptions.Builder()
                        .setPopUpTo(R.id.homeFragment, true)
                        .build()
                    navController.navigate(R.id.loginFragment, null, opts)
                    true
                }
                else -> false
            }
        }

        val navHost = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHost.navController

        toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        navController.addOnDestinationChangedListener { _, dest, _ ->
            val logoutItem = toolbar.menu.findItem(R.id.action_logout)
            val ordersItem = toolbar.menu.findItem(R.id.action_orders)

            when (dest.id) {
                R.id.loginFragment, R.id.signupFragment -> {
                    toolbar.title = ""
                    logoutItem?.isVisible = false
                    ordersItem?.isVisible = false
                    toolbar.navigationIcon = null
                }

                R.id.homeFragment -> {
                    toolbar.title = getString(R.string.shop_now)
                    logoutItem?.isVisible = true
                    ordersItem?.isVisible = true
                    toolbar.navigationIcon =
                        ContextCompat.getDrawable(this, R.drawable.ic_arrow_back)
                }

                R.id.ordersFragment -> {
                    toolbar.title = dest.label?.toString() ?: ""
                    logoutItem?.isVisible = true
                    ordersItem?.isVisible = false
                    toolbar.navigationIcon =
                        ContextCompat.getDrawable(this, R.drawable.ic_arrow_back)
                }

                else -> {
                    toolbar.title = dest.label?.toString() ?: ""
                    logoutItem?.isVisible = false
                    ordersItem?.isVisible = false
                    toolbar.navigationIcon =
                        ContextCompat.getDrawable(this, R.drawable.ic_arrow_back)
                }
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp() || super.onSupportNavigateUp()
    }
}
