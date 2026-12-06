package com.baihaki.langganan

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.baihaki.langganan.databinding.ActivityBerandaBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.FirebaseAuth

// Halaman BERANDA (sementara). Daftar langganan ditambahkan di tahap berikutnya.
class BerandaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBerandaBinding
    private lateinit var auth: FirebaseAuth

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

        // Tampilkan nama dan email pengguna
        var nama = pengguna.displayName
        if (nama.isNullOrEmpty()) {
            nama = getString(R.string.default_user_name)
        }
        binding.teksSapaan.text = getString(R.string.home_greeting, nama)
        binding.teksEmail.text = pengguna.email

        binding.tombolKeluar.setOnClickListener {
            tanyaKeluar()
        }
    }

    // Munculkan dialog konfirmasi sebelum keluar
    private fun tanyaKeluar() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.logout_confirm_title)
            .setMessage(R.string.logout_confirm_message)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.logout) { _, _ ->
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
}
