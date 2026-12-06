package com.baihaki.langganan

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import com.baihaki.langganan.databinding.FragmentProfilBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth

// Halaman PROFIL: nama, email, pengaturan pengingat, versi aplikasi, dan tombol keluar.
class ProfilFragment : Fragment() {

    private var _binding: FragmentProfilBinding? = null
    private val binding get() = _binding!!

    // Untuk meminta izin notifikasi saat aplikasi berjalan (runtime)
    private val mintaIzin = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { diizinkan ->
        if (_binding == null) return@registerForActivityResult

        if (diizinkan) {
            nyalakanPengingat()
        } else {
            // Izin ditolak: matikan pengingat, aplikasi tetap berjalan normal
            Pengingat.simpanAktif(requireContext(), false)
            binding.saklarPengingat.isChecked = false
            Snackbar.make(binding.root, R.string.permission_denied, Snackbar.LENGTH_LONG).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfilBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val pengguna = FirebaseAuth.getInstance().currentUser
        var nama = pengguna?.displayName ?: ""
        if (nama.isEmpty()) {
            nama = getString(R.string.default_user_name)
        }

        binding.teksNama.text = nama
        binding.teksEmail.text = pengguna?.email
        binding.teksInisial.text = nama.take(1).uppercase()

        // Saklar pengingat: menyala hanya jika diaktifkan DAN izin sudah diberikan
        val konteks = requireContext()
        binding.saklarPengingat.isChecked =
            Pengingat.aktif(konteks) && Pengingat.izinDiberikan(konteks)

        binding.saklarPengingat.setOnCheckedChangeListener { _, nyala ->
            if (nyala) {
                if (Pengingat.izinDiberikan(requireContext())) {
                    nyalakanPengingat()
                } else {
                    mintaIzinNotifikasi()
                }
            } else {
                Pengingat.simpanAktif(requireContext(), false)
                Pengingat.batalkan(requireContext())
            }
        }

        binding.tombolUjiNotifikasi.setOnClickListener {
            if (Pengingat.izinDiberikan(requireContext())) {
                Pengingat.kirimUji(requireContext())
            } else {
                mintaIzinNotifikasi()
            }
        }

        binding.tombolKeluar.setOnClickListener {
            tanyaKeluar()
        }
    }

    private fun mintaIzinNotifikasi() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            mintaIzin.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun nyalakanPengingat() {
        val konteks = requireContext()
        Pengingat.simpanAktif(konteks, true)
        Pengingat.jadwalkan(konteks)
        Pengingat.cekSekarang(konteks)
        binding.saklarPengingat.isChecked = true
        Toast.makeText(konteks, R.string.reminder_on, Toast.LENGTH_SHORT).show()
    }

    // Munculkan dialog konfirmasi sebelum keluar
    private fun tanyaKeluar() {
        val email = FirebaseAuth.getInstance().currentUser?.email ?: ""
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.logout_confirm_title)
            .setMessage(getString(R.string.logout_confirm_message, email))
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.logout) { _, _ ->
                Pengingat.batalkan(requireContext())
                FirebaseAuth.getInstance().signOut()
                val intent = Intent(requireContext(), MasukActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
