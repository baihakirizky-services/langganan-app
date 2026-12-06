package com.baihaki.langganan

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.baihaki.langganan.databinding.ActivityBerandaBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ListenerRegistration

// Halaman BERANDA: menampilkan total per bulan dan daftar semua langganan.
class BerandaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBerandaBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var adapter: LanggananAdapter

    // "Pendengar" data dari Firestore. Daftar otomatis ter-update kalau data berubah.
    private var pendengarData: ListenerRegistration? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        auth = FirebaseAuth.getInstance()

        // Kalau belum login, kembali ke halaman Masuk
        val pengguna = auth.currentUser
        if (pengguna == null) {
            pindahKeMasuk()
            return
        }

        binding = ActivityBerandaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Sapaan dengan nama pengguna
        var nama = pengguna.displayName
        if (nama.isNullOrEmpty()) {
            nama = getString(R.string.default_user_name)
        }
        binding.teksSapaan.text = getString(R.string.home_greeting, nama)

        // Siapkan daftar (RecyclerView)
        adapter = LanggananAdapter { dataDiklik ->
            bukaForm(dataDiklik)
        }
        binding.daftarLangganan.layoutManager = LinearLayoutManager(this)
        binding.daftarLangganan.adapter = adapter

        // Tombol-tombol
        binding.tombolTambah.setOnClickListener {
            bukaForm(null)
        }
        binding.tombolAkun.setOnClickListener {
            tanyaKeluar()
        }
        binding.tombolCobaLagi.setOnClickListener {
            muatData()
        }

        muatData()
    }

    // Ambil data langganan dari Firestore, diurutkan dari tagihan terdekat
    private fun muatData() {
        tampilkanKeadaan("loading")
        pendengarData?.remove()

        pendengarData = Database.koleksiLangganan()
            .orderBy("tanggalTagih")
            .addSnapshotListener { hasil, error ->
                if (error != null) {
                    tampilkanKeadaan("error")
                    return@addSnapshotListener
                }

                val daftar = hasil?.toObjects(Langganan::class.java) ?: emptyList()
                adapter.isiData(daftar)
                hitungTotal(daftar)

                if (daftar.isEmpty()) {
                    tampilkanKeadaan("kosong")
                } else {
                    tampilkanKeadaan("ada data")
                }
            }
    }

    // Hitung total pengeluaran per bulan.
    // Langganan tahunan dibagi 12 supaya jadi per bulan.
    private fun hitungTotal(daftar: List<Langganan>) {
        var total = 0L
        for (data in daftar) {
            if (data.siklus == getString(R.string.cycle_yearly)) {
                total += data.harga / 12
            } else {
                total += data.harga
            }
        }
        binding.teksTotal.text = Format.rupiah(total)
        binding.teksJumlah.text = getString(R.string.home_total_count, daftar.size)
    }

    // Atur apa yang tampil: loading, kosong, error, atau daftar data
    private fun tampilkanKeadaan(keadaan: String) {
        binding.loading.visibility = View.GONE
        binding.layoutKosong.visibility = View.GONE
        binding.layoutError.visibility = View.GONE
        binding.daftarLangganan.visibility = View.GONE

        when (keadaan) {
            "loading" -> binding.loading.visibility = View.VISIBLE
            "kosong" -> binding.layoutKosong.visibility = View.VISIBLE
            "error" -> binding.layoutError.visibility = View.VISIBLE
            else -> binding.daftarLangganan.visibility = View.VISIBLE
        }
    }

    // Buka form. Kalau data == null berarti TAMBAH, kalau ada isinya berarti EDIT.
    private fun bukaForm(data: Langganan?) {
        val intent = Intent(this, FormLanggananActivity::class.java)
        if (data != null) {
            intent.putExtra(FormLanggananActivity.DATA_LANGGANAN, data)
        }
        startActivity(intent)
    }

    // Munculkan dialog konfirmasi sebelum keluar
    private fun tanyaKeluar() {
        val email = auth.currentUser?.email ?: ""
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.logout_confirm_title)
            .setMessage(getString(R.string.logout_confirm_message, email))
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.logout) { _, _ ->
                pendengarData?.remove()
                auth.signOut()
                pindahKeMasuk()
            }
            .show()
    }

    private fun pindahKeMasuk() {
        val intent = Intent(this, MasukActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }

    // Hentikan pendengar data saat halaman ditutup
    override fun onDestroy() {
        super.onDestroy()
        pendengarData?.remove()
    }
}
