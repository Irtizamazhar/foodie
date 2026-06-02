package com.example.fooddeliveryapp.ui.auth

import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.OvershootInterpolator
import androidx.appcompat.app.AppCompatActivity
import com.example.fooddeliveryapp.MainActivity
import com.example.fooddeliveryapp.auth.UserSession
import com.example.fooddeliveryapp.databinding.ActivitySplashBinding
import com.example.fooddeliveryapp.local.AppPrefs
import com.example.fooddeliveryapp.ui.onboarding.OnboardingActivity

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.imageLogo.scaleX = 0.5f
        binding.imageLogo.scaleY = 0.5f
        binding.imageLogo.alpha = 0f
        binding.textAppName.alpha = 0f

        binding.imageLogo.animate()
            .scaleX(1f).scaleY(1f).alpha(1f)
            .setDuration(600)
            .setInterpolator(OvershootInterpolator())
            .start()

        binding.textAppName.animate()
            .alpha(1f)
            .setStartDelay(300)
            .setDuration(400)
            .start()

        animateDots()

        handler.postDelayed({ navigateNext() }, 1500)
    }

    private fun animateDots() {
        listOf(binding.dot1, binding.dot2, binding.dot3).forEachIndexed { index, dot ->
            ObjectAnimator.ofFloat(dot, "alpha", 0.3f, 1f, 0.3f).apply {
                duration = 900
                repeatCount = ObjectAnimator.INFINITE
                startDelay = (index * 200).toLong()
                interpolator = AccelerateDecelerateInterpolator()
                start()
            }
        }
    }

    private fun navigateNext() {
        if (!AppPrefs.isOnboardingDone()) {
            startActivity(Intent(this, OnboardingActivity::class.java))
            finish()
            return
        }
        val target = if (UserSession.isLoggedIn()) {
            Intent(this, MainActivity::class.java)
        } else {
            Intent(this, LoginActivity::class.java)
        }
        startActivity(target)
        finish()
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}
