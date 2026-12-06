package com.baihaki.langganan

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.baihaki.langganan.databinding.FragmentProfilBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.FirebaseAuth

// Halaman PROFIL: nama, email, versi aplikasi, dan tombol keluar.
class ProfilFragment : Fragment() {

    private var _binding: FragmentProfilBinding? = null
    private val binding get() = _binding!!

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

        binding.tombolKeluar.setOnClickListener {
            tanyaKeluar()
        }
    }

    // Munculkan dialog konfirmasi sebelum keluar
    private fun tanyaKeluar() {
        val email = FirebaseAuth.getInstance().currentUser?.email ?: ""
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.logout_confirm_title)
            .setMessage(getString(R.string.logout_confirm_message, email))
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.logout) { _, _ ->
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
