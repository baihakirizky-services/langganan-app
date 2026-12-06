package com.baihaki.langganan

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.baihaki.langganan.databinding.ActivityDetailLanggananBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.firestore.ListenerRegistration

// Halaman DETAIL: menampilkan rincian satu langganan, dengan tombol Edit dan Hapus.
class DetailLanggananActivity : AppCompatActivity() {

    companion object {
        const val ID_LANGGANAN = "id_langganan"
    }

    private lateinit var binding: ActivityDetailLanggananBinding
    private var pendengarData: ListenerRegistration? = null

    // Data yang sedang ditampilkan
    private var dataSekarang: Langganan? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailLanggananBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val id = intent.getStringExtra(ID_LANGGANAN)
        if (id.isNullOrEmpty()) {
            finish()
            return
        }

        binding.tombolKembali.setOnClickListener { finish() }
        binding.tombolEdit.setOnClickListener { bukaFormEdit() }
        binding.tombolHapus.setOnClickListener { tanyaHapus() }

        // Dengarkan data ini. Kalau diedit, halaman ini ikut ter-update otomatis.
        pendengarData = Database.koleksiLangganan().document(id)
            .addSnapshotListener { dokumen, error ->
                if (error != null) {
                    Toast.makeText(this, R.string.home_error_message, Toast.LENGTH_LONG).show()
                    return@addSnapshotListener
                }

                // Kalau datanya sudah dihapus, tutup halaman ini
                if (dokumen == null || !dokumen.exists()) {
                    finish()
                    return@addSnapshotListener
                }

                val data = dokumen.toObject(Langganan::class.java)
                if (data != null) {
                    tampilkanData(data)
                }
            }
    }

    private fun tampilkanData(data: Langganan) {
        dataSekarang = data
        binding.loading.visibility = View.GONE
        binding.isiDetail.visibility = View.VISIBLE

        // Lingkaran huruf berwarna sesuai kategori
        val warna = ContextCompat.getColor(this, Format.warnaKategori(data.kategori))
        binding.teksHuruf.text = data.nama.take(1).uppercase()
        binding.teksHuruf.backgroundTintList = ColorStateList.valueOf(warna)

        binding.teksNama.text = data.nama
        binding.teksHarga.text = Format.rupiah(data.harga)
        if (data.siklus == getString(R.string.cycle_yearly)) {
            binding.teksPer.text = getString(R.string.per_year)
        } else {
            binding.teksPer.text = getString(R.string.per_month)
        }

        binding.teksKategori.text = data.kategori
        binding.teksSiklus.text = data.siklus
        binding.teksTanggal.text = Format.tanggal(data.tanggalTagih)
        binding.teksSisa.text = Format.teksSisa(this, data.tanggalTagih)

        // Warna sisa waktu: merah jika lewat, oranye jika 3 hari lagi atau kurang
        val sisa = Format.sisaHari(data.tanggalTagih)
        val warnaSisa = when {
            sisa < 0 -> R.color.ios_red
            sisa <= 3 -> R.color.ios_orange
            else -> R.color.text_secondary
        }
        binding.teksSisa.setTextColor(ContextCompat.getColor(this, warnaSisa))

        // Catatan hanya tampil kalau ada isinya
        if (data.catatan.isEmpty()) {
            binding.bagianCatatan.visibility = View.GONE
        } else {
            binding.bagianCatatan.visibility = View.VISIBLE
            binding.teksCatatan.text = data.catatan
        }
    }

    private fun bukaFormEdit() {
        val data = dataSekarang ?: return
        val intent = Intent(this, FormLanggananActivity::class.java)
        intent.putExtra(FormLanggananActivity.DATA_LANGGANAN, data)
        startActivity(intent)
    }

    // Munculkan dialog konfirmasi sebelum menghapus
    private fun tanyaHapus() {
        val data = dataSekarang ?: return
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.delete_confirm_title)
            .setMessage(getString(R.string.delete_confirm_message, data.nama))
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete) { _, _ ->
                pendengarData?.remove()
                Database.koleksiLangganan().document(data.id).delete()
                    .addOnFailureListener {
                        Toast.makeText(applicationContext, R.string.delete_failed, Toast.LENGTH_LONG).show()
                    }
                Toast.makeText(this, R.string.deleted, Toast.LENGTH_SHORT).show()
                finish()
            }
            .show()
    }

    override fun onDestroy() {
        super.onDestroy()
        pendengarData?.remove()
    }
}
