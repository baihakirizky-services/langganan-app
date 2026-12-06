package com.baihaki.langganan

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.baihaki.langganan.databinding.FragmentRingkasanBinding
import com.baihaki.langganan.databinding.ItemKategoriBinding
import com.google.firebase.firestore.ListenerRegistration

// Halaman RINGKASAN: total per bulan, per tahun, tagihan terdekat, dan rincian per kategori.
class RingkasanFragment : Fragment() {

    private var _binding: FragmentRingkasanBinding? = null
    private val binding get() = _binding!!

    private var pendengarData: ListenerRegistration? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRingkasanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        pendengarData = Database.koleksiLangganan()
            .orderBy("tanggalTagih")
            .addSnapshotListener { hasil, error ->
                if (_binding == null) return@addSnapshotListener
                binding.loading.visibility = View.GONE

                if (error != null) {
                    tampilkanPesan(getString(R.string.home_error_message))
                    return@addSnapshotListener
                }

                val daftar = hasil?.toObjects(Langganan::class.java) ?: emptyList()
                if (daftar.isEmpty()) {
                    tampilkanPesan(getString(R.string.summary_empty))
                } else {
                    tampilkanRingkasan(daftar)
                }
            }
    }

    private fun tampilkanPesan(pesan: String) {
        binding.isiRingkasan.visibility = View.GONE
        binding.teksPesan.visibility = View.VISIBLE
        binding.teksPesan.text = pesan
    }

    private fun tampilkanRingkasan(daftar: List<Langganan>) {
        binding.teksPesan.visibility = View.GONE
        binding.isiRingkasan.visibility = View.VISIBLE

        val tahunan = getString(R.string.cycle_yearly)

        // 1. Hitung total per bulan dan per kategori
        var totalBulan = 0L
        val totalKategori = LinkedHashMap<String, Long>()
        for (data in daftar) {
            val biaya = Format.biayaPerBulan(data, tahunan)
            totalBulan += biaya
            totalKategori[data.kategori] = (totalKategori[data.kategori] ?: 0L) + biaya
        }

        binding.teksTotalBulan.text = Format.rupiah(totalBulan)
        binding.teksTotalTahun.text = Format.rupiah(totalBulan * 12)
        binding.teksJumlah.text = getString(R.string.home_total_count, daftar.size)

        // 2. Tagihan terdekat = data pertama (karena sudah diurutkan dari tanggal terdekat)
        val terdekat = daftar[0]
        binding.teksTerdekatNama.text = terdekat.nama
        binding.teksTerdekatTanggal.text = Format.tanggal(terdekat.tanggalTagih)
        binding.teksTerdekatSisa.text = Format.teksSisa(requireContext(), terdekat.tanggalTagih)

        // 3. Buat satu baris untuk setiap kategori (dari yang paling besar)
        binding.wadahKategori.removeAllViews()
        val urutan = totalKategori.entries.sortedByDescending { it.value }
        for (item in urutan) {
            val baris = ItemKategoriBinding.inflate(layoutInflater, binding.wadahKategori, true)
            val persen = if (totalBulan > 0) (item.value * 100 / totalBulan).toInt() else 0
            val warna = ContextCompat.getColor(requireContext(), Format.warnaKategori(item.key))

            baris.teksNamaKategori.text = item.key
            baris.teksJumlahKategori.text =
                getString(R.string.summary_category_amount, Format.rupiah(item.value), persen)
            baris.titikWarna.backgroundTintList = ColorStateList.valueOf(warna)
            baris.barPersen.setIndicatorColor(warna)
            baris.barPersen.progress = persen
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        pendengarData?.remove()
        _binding = null
    }
}
