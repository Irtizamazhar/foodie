package com.example.fooddeliveryapp.ui.auth

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.animation.AnimationUtils
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.fooddeliveryapp.MainActivity
import com.example.fooddeliveryapp.R
import com.example.fooddeliveryapp.databinding.ActivitySignupBinding
import com.example.fooddeliveryapp.ui.viewmodel.PasswordStrength
import com.example.fooddeliveryapp.ui.viewmodel.SignupViewModel
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SignupActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySignupBinding
    private val viewModel: SignupViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.cardSignup.startAnimation(AnimationUtils.loadAnimation(this, R.anim.slide_up))

        binding.buttonBack.setOnClickListener { finish() }
        binding.textGoToLogin.setOnClickListener {
            finish()
        }

        binding.editPassword.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.evaluatePassword(s?.toString().orEmpty())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.buttonSignup.setOnClickListener {
            viewModel.signUp(
                binding.editFullName.text?.toString().orEmpty(),
                binding.editEmail.text?.toString().orEmpty(),
                binding.editPhone.text?.toString().orEmpty(),
                binding.editPassword.text?.toString().orEmpty(),
                binding.editConfirmPassword.text?.toString().orEmpty(),
                binding.checkTerms.isChecked
            )
        }

        observeViewModel()
    }

    private fun observeViewModel() {
        viewModel.loading.observe(this) { loading ->
            binding.progressSignup.visibility = if (loading) View.VISIBLE else View.GONE
            binding.buttonSignup.isEnabled = !loading
        }
        viewModel.passwordStrength.observe(this) { strength ->
            val (progress, color) = when (strength) {
                PasswordStrength.NONE -> 0 to R.color.textHint
                PasswordStrength.WEAK -> 33 to R.color.passwordWeak
                PasswordStrength.MEDIUM -> 66 to R.color.passwordMedium
                PasswordStrength.STRONG -> 100 to R.color.passwordStrong
            }
            binding.progressStrength.progress = progress
            binding.progressStrength.progressDrawable?.setTint(
                ContextCompat.getColor(this, color)
            )
        }
        viewModel.fieldError.observe(this) { errors ->
            binding.layoutFullName.error = errors["fullName"]
            binding.layoutEmail.error = errors["email"]
            binding.layoutPhone.error = errors["phone"]
            binding.layoutPassword.error = errors["password"]
            binding.layoutConfirmPassword.error = errors["confirm"]
            if (errors.containsKey("terms")) {
                Snackbar.make(binding.root, errors["terms"]!!, Snackbar.LENGTH_SHORT).show()
            }
        }
        viewModel.error.observe(this) { msg ->
            msg?.let {
                Snackbar.make(binding.root, it, Snackbar.LENGTH_LONG)
                    .setBackgroundTint(ContextCompat.getColor(this, R.color.snackbarError))
                    .show()
            }
        }
        viewModel.signupSuccess.observe(this) { success ->
            if (success == true) {
                binding.buttonSignup.text = "✓"
                binding.buttonSignup.setBackgroundColor(
                    ContextCompat.getColor(this, R.color.successGreen)
                )
                binding.root.postDelayed({
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                }, 600)
            }
        }
    }
}
