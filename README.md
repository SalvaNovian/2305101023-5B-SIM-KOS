<div align="center">

# Kos Maju Jaya

**Aplikasi Android untuk mengelola kamar, penghuni, dan keuangan kos**

![Android 7.0 ke atas](https://img.shields.io/badge/Android-7.0%2B-16794B?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.3.21-7046C5?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-1769E8?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![Room](https://img.shields.io/badge/Room-2.8.5-12346B?style=for-the-badge&logo=sqlite&logoColor=white)

[Fitur](#fitur-aplikasi) · [Cara menjalankan](#cara-menjalankan-aplikasi) · [Contoh penggunaan](#contoh-penggunaan) · [Kode sumber](#struktur-repositori) · [Galeri](./screenshots/)

</div>

## Deskripsi Proyek

**Kos Maju Jaya** membantu pemilik kos melihat kamar yang tersedia, mencatat siapa yang menempatinya, dan memeriksa pembayaran sewa setiap bulan. Pemilik juga dapat mencatat biaya operasional, membandingkan pemasukan dan pengeluaran selama enam bulan terakhir, serta menyimpan laporan bulanan dalam format PDF.

Saat aplikasi dibuka, pemilik langsung melihat dashboard tanpa perlu login. Data tersimpan di perangkat sehingga pemilik dapat mencatat transaksi tanpa koneksi internet.

Repositori ini berisi kode sumber dan dokumentasi `KosMajuJaya` untuk tugas mata kuliah Pemrograman Mobile di Universitas PGRI Madiun.

| Dashboard | Manajemen Kamar | Laporan Keuangan |
| :---: | :---: | :---: |
| [<img src="./screenshots/tampilan%20menu%20awal.jpg" width="210" alt="Dashboard dengan statistik kamar dan penghuni">](./screenshots/tampilan%20menu%20awal.jpg) | [<img src="./screenshots/daftar%20kamar.jpg" width="210" alt="Daftar kamar beserta harga sewa, fasilitas, dan status">](./screenshots/daftar%20kamar.jpg) | [<img src="./screenshots/laporan%20keuangan.jpg" width="210" alt="Laporan bulanan dengan pilihan Unduh PDF">](./screenshots/laporan%20keuangan.jpg) |

## Identitas Pembuat

| Identitas | Keterangan |
| --- | --- |
| Nama lengkap | [Salva Novian Dinata](https://github.com/SalvaNovian) |
| NIM | `2305101023` |
| Kelas | TIF 7B |
| Program studi | Teknik Informatika |
| Perguruan tinggi | Universitas PGRI Madiun |
| Mata kuliah | Pemrograman Mobile |
| Tahun akademik | 2026/2027 |

## Fitur Aplikasi

| Menu | Fungsi | Tangkapan layar |
| --- | --- | --- |
| **Dashboard** | Menampilkan total kamar, kamar terisi, kamar kosong, dan jumlah penghuni. Ringkasan bulan berjalan disertai grafik pemasukan dan pengeluaran enam bulan terakhir. | [Beranda](./screenshots/tampilan%20menu%20awal.jpg) · [Menu utama](./screenshots/tampilan%20menu%20utama.jpg) |
| **Manajemen Kamar** | Menambah, mengubah, dan menghapus data kamar. Setiap kamar memiliki nomor, harga sewa bulanan, fasilitas, dan status **Kosong** atau **Terisi**. | [Daftar](./screenshots/daftar%20kamar.jpg) · [Tambah](./screenshots/tambah%20kamar.jpg) |
| **Manajemen Penghuni** | Mencatat nama, nomor HP, tanggal masuk, dan kamar penghuni. Saat penghuni pindah kamar, aplikasi memperbarui status kamar lama dan kamar baru. | [Daftar](./screenshots/tampilan%20daftar%20penghuni.jpg) · [Tambah](./screenshots/tambah%20penghuni.jpg) |
| **Pembayaran Sewa** | Mengisi nomor kamar dan nominal sewa saat penghuni dipilih. Pemilik dapat mencatat, mengubah, atau menghapus pembayaran. Aplikasi mencegah pencatatan ganda untuk penghuni dan periode yang sama. | [Daftar](./screenshots/daftar%20pembayaran%20sewa.jpg) · [Tambah](./screenshots/tambah%20daftar%20pembayaran%20sewa.jpg) |
| **Pengeluaran Operasional** | Mencatat tanggal, nominal, dan keterangan biaya. Kategori mencakup listrik, air, internet, kebersihan, perawatan, dan biaya lainnya. | [Daftar](./screenshots/daftar%20pengeluaran.jpg) · [Tambah](./screenshots/tambah%20pengeluaran.jpg) |
| **Laporan Keuangan** | Menampilkan rincian transaksi, total pemasukan, total pengeluaran, dan selisih untuk bulan pilihan. Pemilik dapat mengunduh laporan PDF yang memuat identitas kos. | [Laporan](./screenshots/laporan%20keuangan.jpg) · [PDF](./screenshots/cetak%20laporan%20keuangan%20PDF.jpg) |
| **Pencarian Data** | Mencari kamar berdasarkan nomor, status, atau fasilitas serta mencari penghuni berdasarkan nama atau nomor HP. | [Pencarian](./screenshots/pencarian%20data.jpg) |
| **Riwayat Transaksi** | Mengurutkan transaksi dari tanggal terbaru dan menyaring daftar berdasarkan jenis transaksi. | [Semua](./screenshots/riwayat%20semua%20keuangan.jpg) · [Pemasukan](./screenshots/riwayat%20pemasukan.jpg) · [Pengeluaran](./screenshots/riwayat%20pengeluaran.jpg) |
| **Pengaturan** | Menyimpan nama kos, nama pemilik, dan alamat untuk digunakan pada tampilan aplikasi dan laporan PDF. | [Profil kos](./screenshots/pengaturan%20aplikasi.jpg) |

## Cara Menjalankan Aplikasi

### Persyaratan

| Komponen | Konfigurasi proyek |
| --- | --- |
| Android Studio | Versi yang mendukung Android Gradle Plugin `9.4.1` |
| Android SDK | `compileSdk` dan `targetSdk` 37 |
| Perangkat | HP Android atau emulator dengan Android 7.0 (API 24) ke atas |
| Gradle | Gradle Wrapper `9.6.0` yang disertakan dalam proyek |
| Java | Proyek menetapkan JDK 25 untuk Gradle Daemon. Kompatibilitas kode Java di modul `app` diatur ke Java 11. |

### Instalasi

1. Salin repositori melalui terminal.

   ```bash
   git clone https://github.com/SalvaNovian/2305101023-5B-SIM-KOS.git
   ```

2. Di Android Studio, pilih **File → Open**. Buka folder `2305101023-5B-SIM-KOS` yang berisi `settings.gradle.kts`.
3. Pastikan **Android SDK Platform 37** tersedia di **SDK Manager**. Gunakan koneksi internet saat sinkronisasi pertama untuk mengunduh dependensi, lalu tunggu **Gradle Sync** selesai.
4. Pilih perangkat untuk menjalankan aplikasi.
   - **HP Android** — Aktifkan **Opsi Pengembang → Debugging USB**, hubungkan HP melalui kabel data, lalu setujui permintaan izin di HP.
   - **Emulator** — Jalankan perangkat virtual melalui **Device Manager**.
5. Pilih konfigurasi **app** dan perangkat tujuan di toolbar, lalu klik **Run ▶**. Setelah instalasi selesai, dashboard akan terbuka.

## Contoh Penggunaan

Contoh ini menggunakan satu kamar dan dua transaksi pada bulan yang sama. Gunakan bulan yang belum memiliki transaksi lain agar hasilnya mudah diperiksa.

1. Buka **Manajemen Kamar → +**. Tambahkan kamar `A01` dengan harga sewa `750000` dan status **Kosong**.
2. Di **Manajemen Penghuni**, tambahkan satu penghuni dan pilih kamar `A01`. Setelah disimpan, status kamar berubah menjadi **Terisi**.
3. Di **Pembayaran Sewa**, pilih penghuni tersebut. Periksa nomor kamar dan nominal yang terisi otomatis, pilih periode sewa serta tanggal bayar, lalu tekan **Simpan**.
4. Di **Pengeluaran Operasional**, catat biaya listrik sebesar `125000` pada bulan pembayaran yang sama.
5. Buka **Laporan Keuangan**, pilih bulan transaksi, lalu tekan **Unduh PDF** dan tentukan lokasi penyimpanan.

| Pemasukan sewa | Pengeluaran listrik | Selisih bulan tersebut |
| ---: | ---: | ---: |
| Rp750.000 | Rp125.000 | **Rp625.000** |

> **Periode sewa dan tanggal bayar memiliki fungsi berbeda.** Jika sewa November dibayar pada 2 Desember, pilih November sebagai periode sewa. Aplikasi memasukkan uang tersebut ke laporan Desember karena laporan mengikuti tanggal pembayaran.

## Teknologi yang Digunakan

| Teknologi | Peran dalam aplikasi |
| --- | --- |
| Kotlin, Jetpack Compose, dan Material 3 | Menyusun halaman, formulir, dialog, kartu statistik, dan navigasi. |
| Compose Canvas | Menggambar grafik batang untuk membandingkan pemasukan dan pengeluaran. |
| Room, SQLite, dan KSP | Room mengelola data di SQLite. KSP menghasilkan kode untuk mengakses data saat proyek dikompilasi. |
| Kotlin Coroutines dan Flow | Menjalankan operasi basis data dan mengirim perubahan data ke tampilan. |
| SharedPreferences | Menyimpan nama kos, nama pemilik, dan alamat. |
| Android PdfDocument | Membuat laporan bulanan dalam format PDF. |

## Arsitektur Aplikasi

`MainActivity` mengatur halaman yang aktif dan menangani tombol kembali. Dari halaman fitur, tombol kembali membawa pengguna ke dashboard. Dari dashboard, aplikasi meminta konfirmasi sebelum keluar.

Setiap halaman Compose membaca data melalui *Data Access Object* (DAO) milik Room. Saat pemilik menyimpan pembayaran, Room memperbarui hasil kueri yang diamati melalui `Flow`. Compose membaca hasil tersebut dengan `collectAsState()` sehingga daftar transaksi dan ringkasan keuangan mengikuti perubahan data.

## Konfigurasi Database

Room membuat basis data SQLite lokal bernama `kos_database` saat pertama kali diakses. Skema versi **4** memiliki empat tabel. Konfigurasi migrasi dari versi 1 hingga 4 tersedia di [AppDatabase.kt](./app/src/main/java/data/AppDatabase.kt). Aplikasi dapat dijalankan tanpa menyiapkan server basis data.

| Tabel | Data dan relasi |
| --- | --- |
| [`kamar`](./app/src/main/java/data/Kamar.kt) | Nomor, harga sewa, fasilitas, dan status kamar. |
| [`penghuni`](./app/src/main/java/data/penghuni.kt) | Nama, nomor HP, tanggal masuk, serta `kamarId` yang mengacu ke kamar. |
| [`pembayaran`](./app/src/main/java/data/pembayaran.kt) | Penghuni, periode sewa, nominal, tanggal bayar, dan keterangan. Kombinasi `penghuniId` dan `periode` harus unik. |
| [`pengeluaran`](./app/src/main/java/data/pengeluaran.kt) | Nama pengeluaran, kategori, nominal, tanggal, dan keterangan. |

Profil kos disimpan terpisah melalui `SharedPreferences` dengan nama `pengaturan_kos`.

## Struktur Repositori

| Lokasi | Isi |
| --- | --- |
| [MainActivity.kt](./app/src/main/java/com/example/kosmajujaya/MainActivity.kt) | Dashboard, navigasi, statistik, dan grafik keuangan. |
| [ManajemenKamarScreen.kt](./app/src/main/java/com/example/kosmajujaya/ManajemenKamarScreen.kt) · [ManajemenPenghuniScreen.kt](./app/src/main/java/com/example/kosmajujaya/ManajemenPenghuniScreen.kt) | Pengelolaan kamar, data penghuni, dan perpindahan kamar. |
| [pembayaransewascreen.kt](./app/src/main/java/com/example/kosmajujaya/pembayaransewascreen.kt) · [pengeluaranoperasionalscreen.kt](./app/src/main/java/com/example/kosmajujaya/pengeluaranoperasionalscreen.kt) | Formulir dan daftar transaksi. |
| [laporankeuanganscreen.kt](./app/src/main/java/com/example/kosmajujaya/laporankeuanganscreen.kt) · [laporanpdf.kt](./app/src/main/java/com/example/kosmajujaya/laporanpdf.kt) | Rekap bulanan dan pembuatan dokumen PDF. |
| [pencariandatascreen.kt](./app/src/main/java/com/example/kosmajujaya/pencariandatascreen.kt) · [riwayatscreen.kt](./app/src/main/java/com/example/kosmajujaya/riwayatscreen.kt) · [pengaturanscreen.kt](./app/src/main/java/com/example/kosmajujaya/pengaturanscreen.kt) | Pencarian, riwayat transaksi, dan profil kos. |
| [data/](./app/src/main/java/data/) | Entitas, DAO, dan konfigurasi Room. |
| [res/](./app/src/main/res/) · [AndroidManifest.xml](./app/src/main/AndroidManifest.xml) | Sumber daya antarmuka dan deklarasi komponen Android. |
| [app/build.gradle.kts](./app/build.gradle.kts) · [gradle/](./gradle/) | Konfigurasi modul, katalog versi, Gradle Wrapper, dan JDK. |
| [screenshots/](./screenshots/) | Galeri lengkap tampilan aplikasi. |

## Referensi

- [Kotlin Documentation](https://kotlinlang.org/docs/home.html)
- [Jetpack Compose](https://developer.android.com/compose)
- [Menyimpan data dengan Room](https://developer.android.com/training/data-storage/room)
- [Kotlin Flow di Android](https://developer.android.com/kotlin/flow)
- [Android PdfDocument](https://developer.android.com/reference/android/graphics/pdf/PdfDocument)
- [Menjalankan aplikasi di perangkat Android](https://developer.android.com/studio/run/device)