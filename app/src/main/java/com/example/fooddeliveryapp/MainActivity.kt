package com.example.fooddeliveryapp

import android.content.Intent
import android.os.Bundle
import android.view.animation.AnimationUtils
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import com.example.fooddeliveryapp.auth.ParseManager
import com.example.fooddeliveryapp.auth.UserRepository
import com.example.fooddeliveryapp.auth.UserSession
import com.example.fooddeliveryapp.databinding.ActivityMainBinding
import com.example.fooddeliveryapp.ui.auth.LoginActivity
import com.example.fooddeliveryapp.ui.viewmodel.SepetViewModel
import com.google.android.material.badge.BadgeDrawable
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_GUEST_MODE = "extra_guest_mode"
    }

    private lateinit var binding: ActivityMainBinding
    private var guestMode = false
    lateinit var navController: NavController

    @Inject lateinit var userRepository: UserRepository

    private val sepetViewModel: SepetViewModel by viewModels()
    private var cartBadge: BadgeDrawable? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        guestMode = intent.getBooleanExtra(EXTRA_GUEST_MODE, false)

        if (!guestMode && !UserSession.isLoggedIn()) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.navHostFragment) as NavHostFragment
        navController = navHostFragment.navController
        setupBottomNav()
        observeCartBadge()
        refreshCartBadge()
    }

    fun navigateToHome() {
        if (!::binding.isInitialized) return
        if (navController.currentDestination?.id != R.id.anasayfaFragment) {
            navController.popBackStack(R.id.anasayfaFragment, false)
        }
        binding.bottomNav.selectedItemId = R.id.anasayfaFragment
    }

    fun refreshCartBadge() {
        if (!::binding.isInitialized) return
        sepetViewModel.sepettekiYemekleriGetir()
    }

    private fun observeCartBadge() {
        sepetViewModel.sepetYemeklerListesi.observe(this) { items ->
            if (!::binding.isInitialized) return@observe
            val count = items.sumOf { it.yemek_siparis_adet }
            if (count > 0) {
                val badge = binding.bottomNav.getOrCreateBadge(R.id.sepetFragment)
                badge.isVisible = true
                badge.number = count
                badge.badgeGravity = BadgeDrawable.TOP_END
                cartBadge = badge
            } else {
                binding.bottomNav.removeBadge(R.id.sepetFragment)
                cartBadge = null
            }
        }
    }

    private fun setupBottomNav() {
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.anasayfaFragment -> {
                    if (navController.currentDestination?.id != R.id.anasayfaFragment) {
                        navController.popBackStack(R.id.anasayfaFragment, false)
                    }
                    animateTab(item.itemId)
                    true
                }
                R.id.sepetFragment -> {
                    if (navController.currentDestination?.id != R.id.sepetFragment) {
                        navController.navigate(R.id.sepetFragment)
                    }
                    animateTab(item.itemId)
                    true
                }
                else -> false
            }
        }
    }

    private fun animateTab(itemId: Int) {
        if (!::binding.isInitialized) return
        val view = binding.bottomNav.findViewById<android.view.View>(itemId)
        view?.startAnimation(AnimationUtils.loadAnimation(this, R.anim.bounce))
    }

    fun showLogoutDialog() {
        if (!UserSession.isLoggedIn()) return
        AlertDialog.Builder(this)
            .setTitle(R.string.logout)
            .setMessage(R.string.logout_confirm)
            .setPositiveButton(R.string.logout) { _, _ ->
                userRepository.logout()
                startActivity(Intent(this, LoginActivity::class.java))
                finishAffinity()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        if (::binding.isInitialized) {
            refreshCartBadge()
        }
    }
}
