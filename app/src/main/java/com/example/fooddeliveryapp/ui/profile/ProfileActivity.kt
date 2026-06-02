package com.example.fooddeliveryapp.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.fooddeliveryapp.R
import com.example.fooddeliveryapp.auth.LocalAuthStore
import com.example.fooddeliveryapp.auth.UserRepository
import com.example.fooddeliveryapp.auth.UserSession
import com.example.fooddeliveryapp.databinding.ActivityProfileBinding
import com.example.fooddeliveryapp.ui.auth.LoginActivity
import com.example.fooddeliveryapp.ui.orders.OrdersActivity
import com.example.fooddeliveryapp.ui.settings.SettingsActivity
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class ProfileActivity : AppCompatActivity() {

    @Inject lateinit var userRepository: UserRepository

    private lateinit var binding: ActivityProfileBinding
    private var loggedIn = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.buttonBack.setOnClickListener { finish() }
        loggedIn = UserSession.isLoggedIn()
        bindProfile()
        setupActions()
    }

    private fun bindProfile() {
        binding.textProfileAvatar.text = UserSession.avatarLetter()
        binding.editFullName.setText(UserSession.displayName())
        binding.editEmail.setText(UserSession.currentEmail().orEmpty())
        binding.editPhone.setText(UserSession.currentPhone())

        if (loggedIn) {
            binding.buttonSaveProfile.visibility = View.VISIBLE
            binding.buttonLogout.visibility = View.VISIBLE
            binding.buttonLoginFromProfile.visibility = View.GONE
            binding.editFullName.isEnabled = true
            binding.editPhone.isEnabled = true
        } else {
            binding.buttonSaveProfile.visibility = View.GONE
            binding.buttonLogout.visibility = View.GONE
            binding.buttonLoginFromProfile.visibility = View.VISIBLE
            binding.editFullName.isEnabled = false
            binding.editPhone.isEnabled = false
        }
    }

    private fun setupActions() {
        binding.buttonSaveProfile.setOnClickListener {
            if (!loggedIn) return@setOnClickListener
            binding.progressProfile.visibility = View.VISIBLE
            val result = LocalAuthStore.updateProfile(
                fullName = binding.editFullName.text?.toString().orEmpty(),
                phone = binding.editPhone.text?.toString().orEmpty()
            )
            binding.progressProfile.visibility = View.GONE
            result.fold(
                onSuccess = {
                    Snackbar.make(binding.root, R.string.profile_saved, Snackbar.LENGTH_SHORT).show()
                    setResult(RESULT_OK)
                },
                onFailure = {
                    Snackbar.make(binding.root, it.message ?: "Save failed", Snackbar.LENGTH_LONG).show()
                }
            )
        }

        binding.buttonMyOrders.setOnClickListener {
            startActivity(Intent(this, OrdersActivity::class.java))
        }

        binding.buttonSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        binding.buttonLoginFromProfile.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        binding.buttonLogout.setOnClickListener {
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
    }
}
