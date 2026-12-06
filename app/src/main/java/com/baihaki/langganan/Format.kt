package com.baihaki.langganan

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Kumpulan fungsi bantu untuk menampilkan angka, tanggal, dan warna.
object Format {

    private val indonesia = Locale.forLanguageTag("id-ID")

    // 54000  ->  "Rp 54.000"
    fun rupiah(angka: Long): String {
        return "Rp " + NumberFormat.getNumberInstance(indonesia).format(angka)
    }

    // milidetik  ->  "12 Des 2026"
    fun tanggal(milidetik: Long): String {
        return SimpleDateFormat("d MMM yyyy", indonesia).format(Date(milidetik))
    }

    // milidetik  ->  "12 Des"
    fun tanggalPendek(milidetik: Long): String {
        return SimpleDateFormat("d MMM", indonesia).format(Date(milidetik))
    }

    // Warna lingkaran sesuai kategori
    fun warnaKategori(kategori: String): Int {
        return when (kategori) {
            "Hiburan" -> R.color.ios_red
            "Musik" -> R.color.ios_pink
            "Internet" -> R.color.ios_blue
            "Cicilan" -> R.color.ios_orange
            "Pendidikan" -> R.color.ios_green
            else -> R.color.ios_gray
        }
    }
}
