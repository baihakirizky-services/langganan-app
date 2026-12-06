package com.baihaki.langganan

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.baihaki.langganan.databinding.ItemLanggananBinding

// Adapter = penghubung antara daftar data dan RecyclerView.
// "saatDiklik" dijalankan ketika satu baris diketuk.
class LanggananAdapter(
    private val saatDiklik: (Langganan) -> Unit
) : RecyclerView.Adapter<LanggananAdapter.BarisViewHolder>() {

    private var daftar: List<Langganan> = emptyList()

    // Ganti isi daftar lalu tampilkan ulang
    fun isiData(dataBaru: List<Langganan>) {
        daftar = dataBaru
        notifyDataSetChanged()
    }

    class BarisViewHolder(val binding: ItemLanggananBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BarisViewHolder {
        val binding = ItemLanggananBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return BarisViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return daftar.size
    }

    override fun onBindViewHolder(holder: BarisViewHolder, position: Int) {
        val data = daftar[position]
        val tampilan = holder.binding
        val context = tampilan.root.context

        // Huruf awal nama di dalam lingkaran berwarna
        tampilan.teksHuruf.text = data.nama.take(1).uppercase()
        val warna = ContextCompat.getColor(context, Format.warnaKategori(data.kategori))
        tampilan.teksHuruf.backgroundTintList = ColorStateList.valueOf(warna)

        tampilan.teksNama.text = data.nama
        tampilan.teksInfo.text = context.getString(R.string.item_info, data.siklus, data.kategori)
        tampilan.teksHarga.text = Format.rupiah(data.harga)
        tampilan.teksTanggal.text = context.getString(
            R.string.item_due, Format.tanggalPendek(data.tanggalTagih)
        )

        tampilan.root.setOnClickListener {
            saatDiklik(data)
        }
    }
}
