package com.baihaki.langganan

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.baihaki.langganan.databinding.ActivityMasukBinding
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth

// Halaman MASUK (login). Ini layar pertama saat aplikasi dibuka.
class MasukActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMasukBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        auth = FirebaseAuth.getInstance()

        // Kalau sudah pernah login, langsung ke Beranda (tidak perlu login ulang)
        if (auth.currentUser != null) {
            pindahKeBeranda()
            return
        }

        binding = ActivityMasukBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tombolMasuk.setOnClickListener {
            prosesMasuk()
        }

        binding.tombolKeDaftar.setOnClickListener {
            startActivity(Intent(this, DaftarActivity::class.java))
        }
    }

    private fun prosesMasuk() {
        val email = binding.inputEmail.text.toString().trim()
        val sandi = binding.inputSandi.text.toString()

        // Hapus pesan error yang lama
        binding.kolomEmail.error = null
        binding.kolomSandi.error = null

        // Cek input satu per satu
        if (email.isEmpty()) {
            binding.kolomEmail.error = getString(R.string.error_required)
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.kolomEmail.error = getString(R.string.error_email_format)
            return
        }
        if (sandi.isEmpty()) {
            binding.kolomSandi.error = getString(R.string.error_required)
            return
        }

        // Semua input benar, kirim ke Firebase
        tampilkanLoading(true)
        auth.signInWithEmailAndPassword(email, sandi)
            .addOnSuccessListener {
                pindahKeBeranda()
            }
            .addOnFailureListener { error ->
                tampilkanLoading(false)
                val pesan = PesanError.dariFirebase(error)
                Snackbar.make(binding.root, pesan, Snackbar.LENGTH_LONG).show()
            }
    }

    private fun tampilkanLoading(sedangLoading: Boolean) {
        if (sedangLoading) {
            binding.loading.visibility = View.VISIBLE
            binding.tombolMasuk.text = ""
            binding.tombolMasuk.isEnabled = false
        } else {
            binding.loading.visibility = View.GONE
            binding.tombolMasuk.text = getString(R.string.login_button)
            binding.tombolMasuk.isEnabled = true
        }
    }

    private fun pindahKeBeranda() {
        startActivity(Intent(this, BerandaActivity::class.java))
        finish() // tutup halaman ini supaya tombol back tidak kembali ke login
    }
}
