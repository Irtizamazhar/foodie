package com.example.fooddeliveryapp.ui.settings

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.fooddeliveryapp.databinding.ActivitySettingsBinding
import com.example.fooddeliveryapp.local.AppPrefs

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbarSettings.setNavigationOnClickListener { finish() }
        binding.switchDarkMode.isChecked = AppPrefs.isDarkMode()
        binding.switchDarkMode.setOnCheckedChangeListener { _, checked ->
            AppPrefs.setDarkMode(checked)
            recreate()
        }
    }
}
