package com.baihaki.langganan

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.baihaki.langganan.databinding.ActivityFormLanggananBinding
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.dialog.MaterialAlertDialogBuilder

// Halaman FORM untuk TAMBAH langganan baru atau EDIT langganan yang sudah ada.
class FormLanggananActivity : AppCompatActivity() {

    companion object {
        const val DATA_LANGGANAN = "data_langganan"
        private const val SIMPAN_TANGGAL = "simpan_tanggal"
    }

    private lateinit var binding: ActivityFormLanggananBinding

    // Berisi data lama kalau sedang EDIT. Bernilai null kalau sedang TAMBAH.
    private var dataLama: Langganan? = null

    // Tanggal yang dipilih (dalam milidetik). 0 = belum dipilih.
    private var tanggalDipilih: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFormLanggananBinding.inflate(layoutInflater)
        setContentView(binding.root)

        @Suppress("DEPRECATION")
        dataLama = intent.getSerializableExtra(DATA_LANGGANAN) as? Langganan

        if (dataLama == null) {
            // Mode TAMBAH
            binding.judulForm.text = getString(R.string.form_title_add)
        } else {
            // Mode EDIT
            binding.judulForm.text = getString(R.string.form_title_edit)
            binding.kartuHapus.visibility = View.VISIBLE
            if (savedInstanceState == null) {
                isiFormDenganDataLama()
            }
        }

        // Kembalikan tanggal yang dipilih setelah layar diputar
        if (savedInstanceState != null) {
            tanggalDipilih = savedInstanceState.getLong(SIMPAN_TANGGAL, 0)
        }

        // Tombol-tombol
        binding.tombolBatal.setOnClickListener { finish() }
        binding.tombolSimpan.setOnClickListener { prosesSimpan() }
        binding.inputTanggal.setOnClickListener { pilihTanggal() }
        binding.kolomTanggal.setEndIconOnClickListener { pilihTanggal() }
        binding.kartuHapus.setOnClickListener { tanyaHapus() }
    }

    // Simpan tanggal sementara saat layar diputar
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putLong(SIMPAN_TANGGAL, tanggalDipilih)
    }

    // Saat EDIT: tampilkan data lama di dalam form
    private fun isiFormDenganDataLama() {
        val data = dataLama ?: return
        binding.inputNama.setText(data.nama)
        binding.inputHarga.setText(data.harga.toString())
        binding.inputKategori.setText(data.kategori, false)
        binding.inputCatatan.setText(data.catatan)

        if (data.siklus == getString(R.string.cycle_yearly)) {
            binding.pilihanSiklus.check(R.id.tombolTahunan)
        } else {
            binding.pilihanSiklus.check(R.id.tombolBulanan)
        }

        tanggalDipilih = data.tanggalTagih
        binding.inputTanggal.setText(Format.tanggal(data.tanggalTagih))
    }

    // Munculkan kalender untuk memilih tanggal tagihan
    private fun pilihTanggal() {
        var tanggalAwal = tanggalDipilih
        if (tanggalAwal == 0L) {
            tanggalAwal = MaterialDatePicker.todayInUtcMilliseconds()
        }

        val kalender = MaterialDatePicker.Builder.datePicker()
            .setTitleText(getString(R.string.pick_date))
            .setSelection(tanggalAwal)
            .build()

        kalender.addOnPositiveButtonClickListener { tanggal ->
            tanggalDipilih = tanggal
            binding.inputTanggal.setText(Format.tanggal(tanggal))
            binding.kolomTanggal.error = null
        }

        kalender.show(supportFragmentManager, "kalender")
    }

    private fun prosesSimpan() {
        val nama = binding.inputNama.text.toString().trim()
        val harga = binding.inputHarga.text.toString().toLongOrNull()
        val kategori = binding.inputKategori.text.toString()
        val catatan = binding.inputCatatan.text.toString().trim()

        var siklus = getString(R.string.cycle_monthly)
        if (binding.pilihanSiklus.checkedButtonId == R.id.tombolTahunan) {
            siklus = getString(R.string.cycle_yearly)
        }

        // Hapus pesan error yang lama
        binding.kolomNama.error = null
        binding.kolomHarga.error = null
        binding.kolomKategori.error = null
        binding.kolomTanggal.error = null

        // Cek input satu per satu
        if (nama.isEmpty()) {
            binding.kolomNama.error = getString(R.string.error_required)
            return
        }
        if (harga == null || harga <= 0) {
            binding.kolomHarga.error = getString(R.string.error_price_invalid)
            return
        }
        if (kategori.isEmpty()) {
            binding.kolomKategori.error = getString(R.string.error_pick_category)
            return
        }
        if (tanggalDipilih == 0L) {
            binding.kolomTanggal.error = getString(R.string.error_pick_date)
            return
        }

        // Semua input benar, susun datanya
        val dataBaru = Langganan(
            nama = nama,
            harga = harga,
            kategori = kategori,
            siklus = siklus,
            tanggalTagih = tanggalDipilih,
            catatan = catatan
        )

        tampilkanLoading(true)
        val koleksi = Database.koleksiLangganan()
        val lama = dataLama

        // Firestore menyimpan data di HP dulu (tetap jalan walau offline),
        // lalu mengirimnya ke server saat ada internet.
        if (lama == null) {
            koleksi.add(dataBaru)
                .addOnFailureListener { gagal(R.string.save_failed) }
        } else {
            koleksi.document(lama.id).set(dataBaru)
                .addOnFailureListener { gagal(R.string.save_failed) }
        }

        Toast.makeText(this, R.string.saved, Toast.LENGTH_SHORT).show()
        finish()
    }

    // Munculkan dialog konfirmasi sebelum menghapus
    private fun tanyaHapus() {
        val lama = dataLama ?: return
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.delete_confirm_title)
            .setMessage(getString(R.string.delete_confirm_message, lama.nama))
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete) { _, _ ->
                hapusData(lama)
            }
            .show()
    }

    private fun hapusData(data: Langganan) {
        tampilkanLoading(true)
        Database.koleksiLangganan().document(data.id).delete()
            .addOnFailureListener { gagal(R.string.delete_failed) }

        Toast.makeText(this, R.string.deleted, Toast.LENGTH_SHORT).show()
        finish()
    }

    // Tampilkan pesan gagal (memakai applicationContext karena halaman sudah ditutup)
    private fun gagal(pesan: Int) {
        Toast.makeText(applicationContext, pesan, Toast.LENGTH_LONG).show()
    }

    private fun tampilkanLoading(sedangLoading: Boolean) {
        if (sedangLoading) {
            binding.loading.visibility = View.VISIBLE
        } else {
            binding.loading.visibility = View.GONE
        }
        binding.tombolSimpan.isEnabled = !sedangLoading
        binding.kartuHapus.isEnabled = !sedangLoading
    }
}
