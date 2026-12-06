package com.baihaki.langganan

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.baihaki.langganan.databinding.ActivityDaftarBinding
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest

// Halaman DAFTAR (buat akun baru).
class DaftarActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDaftarBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDaftarBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        binding.tombolKembali.setOnClickListener {
            finish()
        }

        binding.tombolDaftar.setOnClickListener {
            prosesDaftar()
        }
    }

    private fun prosesDaftar() {
        val nama = binding.inputNama.text.toString().trim()
        val email = binding.inputEmail.text.toString().trim()
        val sandi = binding.inputSandi.text.toString()
        val ulangSandi = binding.inputUlangSandi.text.toString()

        // Hapus pesan error yang lama
        binding.kolomNama.error = null
        binding.kolomEmail.error = null
        binding.kolomSandi.error = null
        binding.kolomUlangSandi.error = null

        // Cek input satu per satu
        if (nama.isEmpty()) {
            binding.kolomNama.error = getString(R.string.error_required)
            return
        }
        if (email.isEmpty()) {
            binding.kolomEmail.error = getString(R.string.error_required)
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.kolomEmail.error = getString(R.string.error_email_format)
            return
        }
        if (sandi.length < 6) {
            binding.kolomSandi.error = getString(R.string.error_password_short)
            return
        }
        if (ulangSandi != sandi) {
            binding.kolomUlangSandi.error = getString(R.string.error_password_mismatch)
            return
        }

        // Semua input benar, buat akun di Firebase
        tampilkanLoading(true)
        auth.createUserWithEmailAndPassword(email, sandi)
            .addOnSuccessListener { hasil ->
                simpanNama(nama, hasil.user)
            }
            .addOnFailureListener { error ->
                tampilkanLoading(false)
                val pesan = PesanError.dariFirebase(error)
                Snackbar.make(binding.root, pesan, Snackbar.LENGTH_LONG).show()
            }
    }

    // Simpan nama pengguna ke akun Firebase, lalu pindah ke Beranda
    private fun simpanNama(nama: String, user: FirebaseUser?) {
        val dataNama = UserProfileChangeRequest.Builder()
            .setDisplayName(nama)
            .build()

        if (user == null) {
            pindahKeBeranda()
            return
        }

        user.updateProfile(dataNama).addOnCompleteListener {
            pindahKeBeranda()
        }
    }

    private fun tampilkanLoading(sedangLoading: Boolean) {
        if (sedangLoading) {
            binding.loading.visibility = View.VISIBLE
            binding.tombolDaftar.text = ""
            binding.tombolDaftar.isEnabled = false
        } else {
            binding.loading.visibility = View.GONE
            binding.tombolDaftar.text = getString(R.string.register_button)
            binding.tombolDaftar.isEnabled = true
        }
    }

    private fun pindahKeBeranda() {
        val intent = Intent(this, BerandaActivity::class.java)
        // Tutup semua halaman sebelumnya (Masuk & Daftar)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }
}
