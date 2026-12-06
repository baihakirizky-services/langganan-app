package com.baihaki.langganan

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth

// "Pekerja" yang dijalankan WorkManager di latar belakang.
// Tugasnya: cek semua langganan, lalu kirim notifikasi untuk
// tagihan yang jatuh tempo HARI INI atau BESOK.
class PengingatWorker(context: Context, params: WorkerParameters) : Worker(context, params) {

    override fun doWork(): Result {
        val context = applicationContext

        // Belum login atau pengingat dimatikan? Tidak perlu cek.
        if (FirebaseAuth.getInstance().currentUser == null) {
            return Result.success()
        }
        if (!Pengingat.aktif(context)) {
            return Result.success()
        }

        return try {
            // Ambil semua data langganan (menunggu sampai selesai)
            val hasil = Tasks.await(Database.koleksiLangganan().get())
            val daftar = hasil.toObjects(Langganan::class.java)

            for (data in daftar) {
                val sisa = Format.sisaHari(data.tanggalTagih)

                val judul = when (sisa) {
                    0L -> context.getString(R.string.reminder_title_today, data.nama)
                    1L -> context.getString(R.string.reminder_title_tomorrow, data.nama)
                    else -> null
                }

                if (judul != null) {
                    val isi = context.getString(
                        R.string.reminder_body,
                        Format.rupiah(data.harga),
                        Format.tanggal(data.tanggalTagih)
                    )
                    // Nomor notifikasi berbeda untuk setiap langganan
                    Pengingat.tampilkanNotifikasi(context, data.id.hashCode(), judul, isi)
                }
            }
            Result.success()
        } catch (e: Exception) {
            // Gagal (misalnya tidak ada internet): coba lagi nanti
            Result.retry()
        }
    }
}
