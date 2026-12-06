package com.baihaki.langganan

import android.content.Context
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// Kumpulan fungsi bantu untuk menampilkan angka, tanggal, dan warna.
object Format {

    private val indonesia = Locale.forLanguageTag("id-ID")

    // Tanggal dari kalender disimpan dalam zona waktu UTC
    private val zonaUtc = TimeZone.getTimeZone("UTC")

    private const val SATU_HARI = 24L * 60 * 60 * 1000

    // 54000  ->  "Rp 54.000"
    fun rupiah(angka: Long): String {
        return "Rp " + NumberFormat.getNumberInstance(indonesia).format(angka)
    }

    // milidetik  ->  "12 Des 2026"
    fun tanggal(milidetik: Long): String {
        val format = SimpleDateFormat("d MMM yyyy", indonesia)
        format.timeZone = zonaUtc
        return format.format(Date(milidetik))
    }

    // milidetik  ->  "12 Des"
    fun tanggalPendek(milidetik: Long): String {
        val format = SimpleDateFormat("d MMM", indonesia)
        format.timeZone = zonaUtc
        return format.format(Date(milidetik))
    }

    // Hitung berapa hari lagi sampai tanggal tagihan.
    // Hasil negatif berarti tanggalnya sudah lewat.
    fun sisaHari(tanggalTagih: Long): Long {
        val hariIni = Calendar.getInstance()
        val hariIniUtc = Calendar.getInstance(zonaUtc)
        hariIniUtc.clear()
        hariIniUtc.set(
            hariIni.get(Calendar.YEAR),
            hariIni.get(Calendar.MONTH),
            hariIni.get(Calendar.DAY_OF_MONTH)
        )
        return (tanggalTagih - hariIniUtc.timeInMillis) / SATU_HARI
    }

    // Ubah sisa hari menjadi kalimat: "Hari ini", "Besok", "5 hari lagi", "Terlewat 2 hari"
    fun teksSisa(context: Context, tanggalTagih: Long): String {
        val sisa = sisaHari(tanggalTagih)
        return when {
            sisa < 0 -> context.getString(R.string.overdue, -sisa)
            sisa == 0L -> context.getString(R.string.due_today)
            sisa == 1L -> context.getString(R.string.due_tomorrow)
            else -> context.getString(R.string.days_left, sisa)
        }
    }

    // Biaya per bulan. Langganan tahunan dibagi 12.
    fun biayaPerBulan(data: Langganan, teksTahunan: String): Long {
        return if (data.siklus == teksTahunan) data.harga / 12 else data.harga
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
