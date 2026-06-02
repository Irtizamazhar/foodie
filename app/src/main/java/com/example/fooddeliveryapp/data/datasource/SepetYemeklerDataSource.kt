package com.example.fooddeliveryapp.data.datasource

import com.example.fooddeliveryapp.auth.UserSession
import com.example.fooddeliveryapp.data.entity.SepetYemekler
import com.example.fooddeliveryapp.retrofit.SepetYemeklerDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.EOFException

class SepetYemeklerDataSource(var sydao: SepetYemeklerDao) {

    private fun kullaniciAdi(): String = UserSession.cartUsername()

    suspend fun sepettekiYemekleriGetir(): List<SepetYemekler> =
        withContext(Dispatchers.IO) {
            try {
                return@withContext sydao.sepettekiYemekleriGetir(kullaniciAdi()).sepet_yemekler
            } catch (e: EOFException) {
                return@withContext listOf<SepetYemekler>()
            }
        }

    suspend fun sepeteYemekEkle(yemek_adi: String,
                                yemek_resim_adi: String,
                                yemek_fiyat: Int,
                                yemek_siparis_adet: Int) {
        sydao.sepeteYemekEkle(yemek_adi, yemek_resim_adi, yemek_fiyat, yemek_siparis_adet, kullaniciAdi())
    }

    suspend fun sepettenYemekSil(sepet_yemek_id: Int) {
        sydao.sepettenYemekSil(sepet_yemek_id, kullaniciAdi())
    }

}