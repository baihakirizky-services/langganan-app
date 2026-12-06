package com.baihaki.langganan

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

// Semua hal tentang NOTIFIKASI PENGINGAT dikumpulkan di sini.
object Pengingat {

    private const val ID_SALURAN = "pengingat_tagihan"
    private const val NAMA_TUGAS = "cek_tagihan_harian"
    private const val NAMA_PENYIMPANAN = "pengaturan"
    private const val KUNCI_AKTIF = "pengingat_aktif"

    // ---------- Pengaturan on/off (disimpan di HP) ----------

    fun aktif(context: Context): Boolean {
        val simpanan = context.getSharedPreferences(NAMA_PENYIMPANAN, Context.MODE_PRIVATE)
        return simpanan.getBoolean(KUNCI_AKTIF, true) // bawaan: menyala
    }

    fun simpanAktif(context: Context, nyala: Boolean) {
        val simpanan = context.getSharedPreferences(NAMA_PENYIMPANAN, Context.MODE_PRIVATE)
        simpanan.edit().putBoolean(KUNCI_AKTIF, nyala).apply()
    }

    // ---------- Izin ----------

    // Android 13 ke atas wajib minta izin notifikasi. Versi lama otomatis diizinkan.
    fun izinDiberikan(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return true
        }
        val status = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
        return status == PackageManager.PERMISSION_GRANTED
    }

    // ---------- Jadwal pengecekan ----------

    // Cek tagihan sekali setiap hari (berjalan walau aplikasi ditutup)
    fun jadwalkan(context: Context) {
        val tugas = PeriodicWorkRequestBuilder<PengingatWorker>(1, TimeUnit.DAYS).build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            NAMA_TUGAS, ExistingPeriodicWorkPolicy.KEEP, tugas
        )
    }

    // Cek tagihan sekarang juga (satu kali)
    fun cekSekarang(context: Context) {
        val tugas = OneTimeWorkRequestBuilder<PengingatWorker>().build()
        WorkManager.getInstance(context).enqueue(tugas)
    }

    fun batalkan(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(NAMA_TUGAS)
    }

    // ---------- Menampilkan notifikasi ----------

    // Saluran notifikasi wajib dibuat di Android 8 ke atas
    fun buatSaluran(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val saluran = NotificationChannel(
                ID_SALURAN,
                context.getString(R.string.reminder_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            )
            saluran.description = context.getString(R.string.reminder_channel_desc)
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(saluran)
        }
    }

    @SuppressLint("MissingPermission")
    fun tampilkanNotifikasi(context: Context, nomor: Int, judul: String, isi: String) {
        // Kalau izin ditolak, jangan lakukan apa-apa (aplikasi tetap aman)
        if (!izinDiberikan(context)) {
            return
        }
        buatSaluran(context)

        // Saat notifikasi diketuk, buka aplikasi
        val intent = Intent(context, MasukActivity::class.java)
        val bukaAplikasi = PendingIntent.getActivity(
            context, 0, intent, PendingIntent.FLAG_IMMUTABLE
        )

        val notifikasi = NotificationCompat.Builder(context, ID_SALURAN)
            .setSmallIcon(R.drawable.ic_autorenew)
            .setColor(ContextCompat.getColor(context, R.color.ios_blue))
            .setContentTitle(judul)
            .setContentText(isi)
            .setContentIntent(bukaAplikasi)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(nomor, notifikasi)
    }

    // Notifikasi percobaan untuk memastikan pengingat berjalan
    fun kirimUji(context: Context) {
        tampilkanNotifikasi(
            context,
            0,
            context.getString(R.string.reminder_test_title),
            context.getString(R.string.reminder_test_body)
        )
    }
}
