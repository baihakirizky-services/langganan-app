package com.baihaki.langganan

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.baihaki.langganan.databinding.FragmentBerandaBinding
import com.google.android.material.chip.Chip
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ListenerRegistration

// Halaman BERANDA: daftar langganan + pencarian + filter kategori.
class BerandaFragment : Fragment() {

    // Cara standar memakai ViewBinding di Fragment
    private var _binding: FragmentBerandaBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: LanggananAdapter
    private var pendengarData: ListenerRegistration? = null

    // Semua data dari Firestore (sebelum dicari/difilter)
    private var semuaData: List<Langganan> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBerandaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Sapaan dengan nama pengguna
        var nama = FirebaseAuth.getInstance().currentUser?.displayName
        if (nama.isNullOrEmpty()) {
            nama = getString(R.string.default_user_name)
        }
        binding.teksSapaan.text = getString(R.string.home_greeting, nama)

        // Siapkan daftar. Saat diketuk, buka halaman detail.
        adapter = LanggananAdapter { dataDiklik ->
            bukaDetail(dataDiklik)
        }
        binding.daftarLangganan.layoutManager = LinearLayoutManager(requireContext())
        binding.daftarLangganan.adapter = adapter

        // Tombol tambah
        binding.tombolTambah.setOnClickListener {
            startActivity(Intent(requireContext(), FormLanggananActivity::class.java))
        }
        binding.tombolCobaLagi.setOnClickListener {
            muatData()
        }

        // Setiap kali teks pencarian berubah, saring ulang daftarnya
        binding.inputCari.doAfterTextChanged {
            terapkanFilter()
        }

        // Setiap kali kategori dipilih, saring ulang daftarnya
        binding.grupKategori.setOnCheckedStateChangeListener { _, _ ->
            terapkanFilter()
        }

        muatData()
    }

    // Ambil data dari Firestore (urut dari tagihan terdekat)
    private fun muatData() {
        tampilkanKeadaan("loading")
        pendengarData?.remove()

        pendengarData = Database.koleksiLangganan()
            .orderBy("tanggalTagih")
            .addSnapshotListener { hasil, error ->
                if (_binding == null) return@addSnapshotListener

                if (error != null) {
                    tampilkanKeadaan("error")
                    return@addSnapshotListener
                }

                semuaData = hasil?.toObjects(Langganan::class.java) ?: emptyList()
                terapkanFilter()
            }
    }

    // Saring data berdasarkan kata pencarian dan kategori yang dipilih
    private fun terapkanFilter() {
        if (_binding == null) return

        val kataCari = binding.inputCari.text.toString().trim().lowercase()

        // Kategori dari chip yang dipilih ("" berarti Semua)
        var kategoriDipilih = ""
        val idChip = binding.grupKategori.checkedChipId
        if (idChip != View.NO_ID && idChip != R.id.chipSemua) {
            val chip = binding.grupKategori.findViewById<Chip>(idChip)
            kategoriDipilih = chip.text.toString()
        }

        // Ambil data yang cocok saja
        val hasilSaring = ArrayList<Langganan>()
        for (data in semuaData) {
            val cocokNama = kataCari.isEmpty() || data.nama.lowercase().contains(kataCari)
            val cocokKategori = kategoriDipilih.isEmpty() || data.kategori == kategoriDipilih
            if (cocokNama && cocokKategori) {
                hasilSaring.add(data)
            }
        }

        adapter.isiData(hasilSaring)

        if (semuaData.isEmpty()) {
            tampilkanKeadaan("kosong")
        } else if (hasilSaring.isEmpty()) {
            tampilkanKeadaan("tidak ditemukan")
        } else {
            tampilkanKeadaan("ada data")
        }
    }

    // Atur apa yang tampil: loading, kosong, tidak ditemukan, error, atau daftar
    private fun tampilkanKeadaan(keadaan: String) {
        binding.loading.visibility = View.GONE
        binding.layoutKosong.visibility = View.GONE
        binding.layoutError.visibility = View.GONE
        binding.daftarLangganan.visibility = View.GONE

        when (keadaan) {
            "loading" -> binding.loading.visibility = View.VISIBLE
            "error" -> binding.layoutError.visibility = View.VISIBLE
            "kosong" -> {
                binding.judulKosong.text = getString(R.string.home_empty_title)
                binding.pesanKosong.text = getString(R.string.home_empty_message)
                binding.ikonKosong.setImageResource(R.drawable.ic_autorenew)
                binding.layoutKosong.visibility = View.VISIBLE
            }
            "tidak ditemukan" -> {
                binding.judulKosong.text = getString(R.string.not_found_title)
                binding.pesanKosong.text = getString(R.string.not_found_message)
                binding.ikonKosong.setImageResource(R.drawable.ic_cari)
                binding.layoutKosong.visibility = View.VISIBLE
            }
            else -> binding.daftarLangganan.visibility = View.VISIBLE
        }
    }

    private fun bukaDetail(data: Langganan) {
        val intent = Intent(requireContext(), DetailLanggananActivity::class.java)
        intent.putExtra(DetailLanggananActivity.ID_LANGGANAN, data.id)
        startActivity(intent)
    }

    // Bersihkan saat tampilan halaman dihancurkan
    override fun onDestroyView() {
        super.onDestroyView()
        pendengarData?.remove()
        _binding = null
    }
}
