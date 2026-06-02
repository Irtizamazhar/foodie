package com.example.fooddeliveryapp.ui.fragment

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import com.example.fooddeliveryapp.R
import com.example.fooddeliveryapp.auth.UserSession
import com.example.fooddeliveryapp.databinding.FragmentAnasayfaBinding
import com.example.fooddeliveryapp.local.ProductFilter
import com.example.fooddeliveryapp.ui.adapter.BannerAdapter
import com.example.fooddeliveryapp.ui.adapter.BannerItem
import com.example.fooddeliveryapp.ui.adapter.ShimmerAdapter
import com.example.fooddeliveryapp.ui.adapter.YemeklerAdapter
import com.example.fooddeliveryapp.ui.profile.ProfileActivity
import com.example.fooddeliveryapp.ui.viewmodel.AnasayfaViewModel
import com.google.android.material.chip.Chip
import com.google.android.material.tabs.TabLayoutMediator
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AnasayfaFragment : Fragment() {

    private lateinit var binding: FragmentAnasayfaBinding
    private val viewModel: AnasayfaViewModel by viewModels()
    private var allProducts = listOf<com.example.fooddeliveryapp.data.entity.Yemekler>()
    private var selectedFilter = ProductFilter.ALL
    private var searchQuery = ""
    private val bannerHandler = Handler(Looper.getMainLooper())
    private var bannerRunnable: Runnable? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_anasayfa, container, false)
        binding.anasayfaFragment = this
        binding.textGreeting.text = getString(R.string.greeting, UserSession.displayName())
        binding.textAvatar.text = UserSession.avatarLetter()
        binding.textAvatar.setOnClickListener {
            startActivity(Intent(requireContext(), ProfileActivity::class.java))
        }

        applyTopInsets()
        setupBanner()
        setupShimmer()
        setupSearch()
        setupCategoryChips()

        viewModel.yemeklerListesi.observe(viewLifecycleOwner) { list ->
            binding.rvShimmer.visibility = View.GONE
            binding.rvProducts.visibility = View.VISIBLE
            allProducts = list
            applyFilters()
        }

        return binding.root
    }

    private fun setupShimmer() {
        binding.rvShimmer.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.rvShimmer.adapter = ShimmerAdapter()
        binding.rvProducts.visibility = View.GONE
        binding.rvShimmer.visibility = View.VISIBLE
    }

    private fun applyTopInsets() {
        val baseTop = resources.getDimensionPixelSize(R.dimen.home_top_margin)
        ViewCompat.setOnApplyWindowInsetsListener(binding.homeRoot) { _, insets ->
            val top = baseTop + insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            (binding.textGreeting.layoutParams as ConstraintLayout.LayoutParams).topMargin = top
            (binding.textAvatar.layoutParams as ConstraintLayout.LayoutParams).topMargin = top
            insets
        }
        ViewCompat.requestApplyInsets(binding.homeRoot)
    }

    private fun setupBanner() {
        val banners = listOf(
            BannerItem(getString(R.string.banner_unsplash_1), getString(R.string.banner_title_1)),
            BannerItem(getString(R.string.banner_unsplash_2), getString(R.string.banner_title_2))
        )
        val adapter = BannerAdapter(banners)
        binding.viewPagerBanner.adapter = adapter
        binding.viewPagerBanner.offscreenPageLimit = banners.size
        val pageMargin = resources.getDimensionPixelSize(R.dimen.banner_page_margin)
        binding.viewPagerBanner.setPageTransformer { page, position ->
            page.translationX = -pageMargin * position
            val scale = 0.92f + (1f - kotlin.math.abs(position)) * 0.08f
            page.scaleY = scale
            page.alpha = 0.75f + (1f - kotlin.math.abs(position)) * 0.25f
        }
        TabLayoutMediator(binding.tabBannerDots, binding.viewPagerBanner) { _, _ -> }.attach()

        bannerRunnable = object : Runnable {
            override fun run() {
                val next = (binding.viewPagerBanner.currentItem + 1) % banners.size
                binding.viewPagerBanner.setCurrentItem(next, true)
                bannerHandler.postDelayed(this, 4000)
            }
        }
        bannerHandler.postDelayed(bannerRunnable!!, 4000)
    }

    private fun setupCategoryChips() {
        val filters = listOf(
            ProductFilter.ALL to R.string.filter_all,
            ProductFilter.FAVORITES to R.string.filter_favorites,
            ProductFilter.DRINKS to R.string.filter_drinks,
            ProductFilter.SWEETS to R.string.filter_sweets,
            ProductFilter.MEALS to R.string.filter_meals
        )
        binding.chipGroupCategory.removeAllViews()
        filters.forEachIndexed { index, (filter, labelRes) ->
            val chip = Chip(requireContext()).apply {
                text = getString(labelRes)
                isCheckable = true
                isChecked = index == 0
                setOnCheckedChangeListener { _, checked ->
                    if (checked) {
                        selectedFilter = filter
                        applyFilters()
                    }
                }
            }
            binding.chipGroupCategory.addView(chip)
        }
    }

    private fun setupSearch() {
        binding.editSearch.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchQuery = s?.toString().orEmpty().trim().lowercase()
                applyFilters()
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
    }

    private fun applyFilters() {
        var list = allProducts.filter { selectedFilter.matches(it) }
        if (searchQuery.isNotEmpty()) {
            list = list.filter { it.yemek_adi.lowercase().contains(searchQuery) }
        }
        bindProducts(list)
    }

    private fun bindProducts(list: List<com.example.fooddeliveryapp.data.entity.Yemekler>) {
        val adapter = YemeklerAdapter(requireContext(), list, viewModel) {
            if (selectedFilter == ProductFilter.FAVORITES) applyFilters()
        }
        binding.yemeklerAdapter = adapter
        binding.rvProducts.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.rvProducts.scheduleLayoutAnimation()
    }

    override fun onResume() {
        super.onResume()
        if (::binding.isInitialized) {
            binding.textGreeting.text = getString(R.string.greeting, UserSession.displayName())
            binding.textAvatar.text = UserSession.avatarLetter()
            if (selectedFilter == ProductFilter.FAVORITES) applyFilters()
        }
    }

    override fun onDestroyView() {
        bannerRunnable?.let { bannerHandler.removeCallbacks(it) }
        super.onDestroyView()
    }
}
