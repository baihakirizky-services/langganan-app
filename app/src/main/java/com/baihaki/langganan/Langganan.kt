package com.baihaki.langganan

import com.google.firebase.firestore.DocumentId
import java.io.Serializable

// Bentuk data SATU langganan (entitas utama aplikasi).
// Semua nilai diberi isi awal supaya Firebase bisa membacanya.
data class Langganan(
    @DocumentId
    var id: String = "",          // ID dokumen di Firestore (dibuat otomatis)
    var nama: String = "",        // contoh: Netflix
    var harga: Long = 0,          // contoh: 54000
    var kategori: String = "",    // contoh: Hiburan
    var siklus: String = "",      // Bulanan atau Tahunan
    var tanggalTagih: Long = 0,   // tanggal tagihan berikutnya (dalam milidetik)
    var catatan: String = ""      // boleh kosong
) : Serializable
