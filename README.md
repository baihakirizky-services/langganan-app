# Langganan app

**Aplikasi Pelacak Langganan dan Tagihan Rutin Berbasis Android**

Langganan app membantu mencatat semua langganan (Netflix, Spotify, kuota internet, cicilan, dan lainnya), menghitung total pengeluaran per bulan, serta mengingatkan sebelum tagihan jatuh tempo.

Proyek UAS Mata Kuliah **Mobile Programming**
Nama: **Baihaki Rizky**, Teknik Informatika, Universitas Malikussaleh

---

## ⬇️ Download Aplikasi

**[Download APK terbaru](https://github.com/baihakirizky-services/langganan-app/releases/latest/download/Langganan-app.apk)**

Atau buka halaman [Releases](https://github.com/baihakirizky-services/langganan-app/releases).

Cara pasang: buka file APK di HP Android, lalu izinkan *"Instal dari sumber tidak dikenal"* jika diminta. Minimal Android 7.0.

---

## 📱 Tampilan

| Masuk | Beranda | Detail |
|:---:|:---:|:---:|
| ![Masuk](screenshots/masuk.png) | ![Beranda](screenshots/beranda.png) | ![Detail](screenshots/detail.png) |

| Form | Ringkasan | Profil |
|:---:|:---:|:---:|
| ![Form](screenshots/form.png) | ![Ringkasan](screenshots/ringkasan.png) | ![Profil](screenshots/profil.png) |

---

## ✨ Fitur

| No | Fitur Wajib (Soal UAS) | Implementasi di Aplikasi |
|---|---|---|
| 1 | Autentikasi | Registrasi, login, dan logout dengan **Firebase Authentication**. Sesi tersimpan, dan pesan error berbahasa Indonesia |
| 2 | CRUD + penyimpanan persisten | Tambah, lihat, edit, dan hapus langganan (dengan dialog konfirmasi) di **Cloud Firestore** |
| 3 | Pencarian & filter | Kolom pencarian nama + filter chip kategori, dengan pesan "Tidak ditemukan" |
| 4 | Detail & navigasi | Halaman detail, **BottomNavigationView** (Beranda · Ringkasan · Profil), lebih dari 3 layar |
| 5 | Integrasi fitur perangkat | **Notifikasi** pengingat tagihan (WorkManager), izin diminta saat runtime |
| 6 | UI/UX | Material Design bergaya iOS, loading, empty, dan error state, teks di `strings.xml` |
| 7 | Validasi & stabilitas | Semua form tervalidasi, error jaringan ditangani dengan pesan yang jelas |
| 8 | Deployment | Signed APK di **GitHub Releases** |

**Bonus:** Dark mode otomatis, data tetap bisa dilihat & ditambah saat offline (cache Firestore), halaman Ringkasan per kategori.

---

## 🛠️ Teknologi

| Komponen | Teknologi |
|---|---|
| Bahasa | Kotlin |
| UI | XML + Material Design 3, ViewBinding |
| Login | Firebase Authentication (Email/Password) |
| Database | Cloud Firestore |
| Notifikasi | WorkManager + NotificationCompat |
| Minimal Android | 7.0 (API 24) |

---

## 🗂️ Struktur Data (Firestore)

```
users (koleksi)
 └── {id pengguna} (dokumen)
      └── langganan (koleksi)
           └── {id langganan} (dokumen)
                ├── nama          : String   contoh "Netflix"
                ├── harga         : Number   contoh 54000
                ├── kategori      : String   Hiburan / Musik / Internet / Cicilan / Pendidikan / Lainnya
                ├── siklus        : String   Bulanan / Tahunan
                ├── tanggalTagih  : Number   tanggal tagihan berikutnya (milidetik)
                └── catatan       : String   boleh kosong
```

Aturan keamanan: setiap pengguna hanya bisa membaca dan menulis datanya sendiri.

---

## 📁 Struktur Kode

```
app/src/main/java/com/baihaki/langganan/
├── MasukActivity.kt            Halaman login
├── DaftarActivity.kt           Halaman registrasi
├── BerandaActivity.kt          Wadah menu bawah
├── BerandaFragment.kt          Daftar + pencarian + filter
├── RingkasanFragment.kt        Total & rincian per kategori
├── ProfilFragment.kt           Akun, pengingat, keluar
├── DetailLanggananActivity.kt  Detail satu langganan
├── FormLanggananActivity.kt    Form tambah / edit
├── LanggananAdapter.kt         Adapter RecyclerView
├── Langganan.kt                Model data
├── Database.kt                 Lokasi data di Firestore
├── Format.kt                   Format rupiah, tanggal, warna
├── PesanError.kt               Pesan error Firebase
├── Pengingat.kt                Notifikasi & penjadwalan
└── PengingatWorker.kt          Pengecek tagihan harian
```

---

## ▶️ Menjalankan dari Kode Sumber

1. Clone repo ini lalu buka di Android Studio.
2. Buat proyek di [Firebase Console](https://console.firebase.google.com) dengan package `com.baihaki.langganan`.
3. Taruh file `google-services.json` di folder `app/` (file ini sengaja tidak di-upload demi keamanan).
4. Aktifkan **Authentication → Email/Password** dan buat **Firestore Database**.
5. Klik **Run ▶**.
