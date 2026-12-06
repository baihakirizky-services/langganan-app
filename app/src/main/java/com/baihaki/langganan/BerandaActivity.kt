package com.baihaki.langganan

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.baihaki.langganan.databinding.ActivityBerandaBinding
import com.google.firebase.auth.FirebaseAuth

// Halaman UTAMA setelah login.
// Berisi menu bawah untuk berpindah antara 3 halaman: Beranda, Ringkasan, Profil.
class BerandaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBerandaBinding

    // Untuk meminta izin notifikasi saat aplikasi berjalan (runtime)
    private val mintaIzin = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { diizinkan ->
        if (diizinkan) {
            Pengingat.jadwalkan(this)
            Pengingat.cekSekarang(this)
        } else {
            // Izin ditolak: pengingat dimatikan, aplikasi tetap berjalan normal
            Pengingat.simpanAktif(this, false)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Kalau belum login, kembali ke halaman Masuk
        if (FirebaseAuth.getInstance().currentUser == null) {
            val intent = Intent(this, MasukActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            return
        }

        binding = ActivityBerandaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Pertama kali dibuka: tampilkan halaman Beranda.
        // (Saat layar diputar, Android otomatis mengembalikan halaman terakhir.)
        if (savedInstanceState == null) {
            tampilkanHalaman(BerandaFragment())
            siapkanPengingat()
        }

        // Saat menu bawah diketuk, ganti halamannya
        binding.menuBawah.setOnItemSelectedListener { menu ->
            when (menu.itemId) {
                R.id.menuBeranda -> tampilkanHalaman(BerandaFragment())
                R.id.menuRingkasan -> tampilkanHalaman(RingkasanFragment())
                R.id.menuProfil -> tampilkanHalaman(ProfilFragment())
            }
            true
        }

        // Tombol back: kalau tidak di Beranda, kembali ke Beranda dulu
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (binding.menuBawah.selectedItemId != R.id.menuBeranda) {
                    binding.menuBawah.selectedItemId = R.id.menuBeranda
                } else {
                    finish()
                }
            }
        })
    }

    // Siapkan pengingat tagihan (kalau pengguna belum mematikannya)
    private fun siapkanPengingat() {
        Pengingat.buatSaluran(this)
        if (!Pengingat.aktif(this)) {
            return
        }

        if (Pengingat.izinDiberikan(this)) {
            Pengingat.jadwalkan(this)
            Pengingat.cekSekarang(this)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            mintaIzin.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun tampilkanHalaman(halaman: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.wadahHalaman, halaman)
            .commit()
    }
}
