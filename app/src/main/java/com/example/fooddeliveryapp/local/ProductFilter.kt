package com.example.fooddeliveryapp.local

import com.example.fooddeliveryapp.data.entity.Yemekler

enum class ProductFilter {
    ALL, FAVORITES, DRINKS, SWEETS, MEALS;

    fun matches(product: Yemekler): Boolean {
        val name = product.yemek_adi.lowercase()
        return when (this) {
            ALL -> true
            FAVORITES -> FavoritesStore.isFavorite(product.yemek_id)
            DRINKS -> drinkKeywords.any { name.contains(it) }
            SWEETS -> sweetKeywords.any { name.contains(it) }
            MEALS -> drinkKeywords.none { name.contains(it) } &&
                sweetKeywords.none { name.contains(it) }
        }
    }

    companion object {
        private val drinkKeywords = listOf(
            "ayran", "kola", "cola", "su ", "çay", "cay", "tea", "coffee", "kahve", "drink", "juice"
        )
        private val sweetKeywords = listOf(
            "baklava", "tatlı", "tatli", "kunefe", "künefe", "dessert", "sweet", "helva", "lokum"
        )
    }
}
