package com.example.fooddeliveryapp.ui.auth

import android.content.Intent
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.ForegroundColorSpan
import android.view.View
import android.view.animation.AnimationUtils
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.fooddeliveryapp.MainActivity
import com.example.fooddeliveryapp.R
import com.example.fooddeliveryapp.databinding.ActivityLoginBinding
import com.example.fooddeliveryapp.ui.viewmodel.LoginViewModel
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val viewModel: LoginViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.cardLogin.startAnimation(AnimationUtils.loadAnimation(this, R.anim.slide_up))
        binding.headerArea.startAnimation(AnimationUtils.loadAnimation(this, R.anim.fade_in))

        setupSignupLink()
        setupLoginButton()
        setupGuestSkip()
        observeViewModel()

        binding.textGoToSignup.setOnClickListener {
            startActivity(Intent(this, SignupActivity::class.java))
            overridePendingTransition(R.anim.fade_in, R.anim.fade_in)
        }

        binding.textForgotPassword.setOnClickListener {
            Snackbar.make(binding.root, "Password reset coming soon", Snackbar.LENGTH_SHORT).show()
        }
    }

    private fun setupLoginButton() {
        binding.buttonLogin.text = getString(R.string.login)
        binding.buttonLogin.setOnClickListener {
            viewModel.login(
                binding.editEmail.text?.toString().orEmpty(),
                binding.editPassword.text?.toString().orEmpty()
            )
        }
    }

    private fun setupGuestSkip() {
        binding.textSkipGuest.visibility = View.VISIBLE
        binding.textSkipGuest.setOnClickListener {
            startActivity(
                Intent(this, MainActivity::class.java)
                    .putExtra(MainActivity.EXTRA_GUEST_MODE, true)
            )
            finish()
        }
    }

    private fun setupSignupLink() {
        val full = getString(R.string.no_account)
        val link = "Sign Up"
        val start = full.indexOf(link)
        if (start >= 0) {
            val span = SpannableString(full)
            span.setSpan(
                ForegroundColorSpan(ContextCompat.getColor(this, R.color.accentOrange)),
                start, start + link.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            span.setSpan(object : ClickableSpan() {
                override fun onClick(widget: View) {
                    startActivity(Intent(this@LoginActivity, SignupActivity::class.java))
                }
            }, start, start + link.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            binding.textGoToSignup.text = span
            binding.textGoToSignup.movementMethod = LinkMovementMethod.getInstance()
        }
    }

    private fun observeViewModel() {
        viewModel.loading.observe(this) { loading ->
            binding.progressLogin.visibility = if (loading) View.VISIBLE else View.GONE
            binding.buttonLogin.isEnabled = !loading
            binding.buttonLogin.text = if (loading) "" else getString(R.string.login)
        }
        viewModel.error.observe(this) { msg ->
            msg?.let {
                Snackbar.make(binding.root, it, Snackbar.LENGTH_LONG)
                    .setBackgroundTint(ContextCompat.getColor(this, R.color.snackbarError))
                    .show()
                viewModel.clearError()
            }
        }
        viewModel.loginSuccess.observe(this) { success ->
            if (success == true) {
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        finishAffinity()
    }
}
