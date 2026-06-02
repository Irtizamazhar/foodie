package com.example.fooddeliveryapp.ui.onboarding

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.example.fooddeliveryapp.R
import com.example.fooddeliveryapp.auth.UserSession
import com.example.fooddeliveryapp.databinding.ActivityOnboardingBinding
import com.example.fooddeliveryapp.databinding.ItemOnboardingPageBinding
import com.example.fooddeliveryapp.local.AppPrefs
import com.example.fooddeliveryapp.MainActivity
import com.example.fooddeliveryapp.ui.auth.LoginActivity
import com.google.android.material.tabs.TabLayoutMediator

class OnboardingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOnboardingBinding
    private val pages = listOf(
        Triple("🍕", R.string.onboarding_title_1, R.string.onboarding_desc_1),
        Triple("🛒", R.string.onboarding_title_2, R.string.onboarding_desc_2),
        Triple("❤️", R.string.onboarding_title_3, R.string.onboarding_desc_3)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.viewPagerOnboarding.adapter = OnboardingPagerAdapter(pages)
        TabLayoutMediator(binding.tabOnboarding, binding.viewPagerOnboarding) { _, _ -> }.attach()

        binding.textSkipOnboarding.setOnClickListener { finishOnboarding() }
        binding.buttonOnboardingNext.setOnClickListener {
            if (binding.viewPagerOnboarding.currentItem < pages.lastIndex) {
                binding.viewPagerOnboarding.currentItem += 1
            } else {
                finishOnboarding()
            }
        }

        binding.viewPagerOnboarding.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                binding.buttonOnboardingNext.text = if (position == pages.lastIndex) {
                    getString(R.string.get_started)
                } else {
                    getString(R.string.next)
                }
            }
        })
    }

    private fun finishOnboarding() {
        AppPrefs.setOnboardingDone()
        val target = if (UserSession.isLoggedIn()) {
            Intent(this, MainActivity::class.java)
        } else {
            Intent(this, LoginActivity::class.java)
        }
        startActivity(target)
        finish()
    }

    private class OnboardingPagerAdapter(
        private val items: List<Triple<String, Int, Int>>
    ) : RecyclerView.Adapter<OnboardingPagerAdapter.Holder>() {

        inner class Holder(val binding: ItemOnboardingPageBinding) : RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
            val binding = ItemOnboardingPageBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
            return Holder(binding)
        }

        override fun getItemCount() = items.size

        override fun onBindViewHolder(holder: Holder, position: Int) {
            val (emoji, titleRes, descRes) = items[position]
            holder.binding.textOnboardingEmoji.text = emoji
            holder.binding.textOnboardingTitle.setText(titleRes)
            holder.binding.textOnboardingDesc.setText(descRes)
        }
    }
}
