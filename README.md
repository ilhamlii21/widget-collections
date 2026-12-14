# Widget Collections (Android)

![Widget Collections Preview](assets/preview.jpg)

Aplikasi widget Android minimalis untuk memantau progres waktu dalam **1 Tahun, 1 Bulan, dan 1 Minggu** langsung dari Home Screen.

[![Download Latest APK](https://img.shields.io/badge/Download-Latest%20APK-22C55E?style=for-the-badge&logo=android&logoColor=white)](https://github.com/ilhamlii21/widget-collections/releases/latest)

---

## Fitur Utama

- **Progres Tahun, Bulan & Minggu:** Header menampilkan tahun berjalan secara dinamis, 3 rasio progres (`Minggu`, `Bulan`, `Tahun`), serta 3 progress bar persentase di bagian bawah.
- **3 Mode Grid Visual:**
  - **Angka:** Menampilkan seluruh tanggal 1 tahun (365/366 hari).
  - **Dot Matrix:** Tampilan titik minimalis yang bersih.
  - **Heatmap:** Kotak *rounded* ala GitHub dengan fitur *Daily Heatmap Log* (Level 0–4).
- **Invert Warna:** Opsi membalik sorotan warna sehingga hari yang sudah lewat berwarna (abu jelas + hijau akhir pekan untuk Angka/Dot, dan full hijau untuk Heatmap).
- **Mode Perhitungan:** Pilih tampilan **Sudah Lewat** atau **Sisa Waktu** (*countdown*).
- **Emoji Tanggal Spesial:** Tandai tanggal penting (ulang tahun, hari libur, target, dll.) dengan emoji pilihanmu langsung di grid.
- **Sinkron Kalender HP (Opsional):** Menandai otomatis tanggal yang memiliki jadwal di kalender perangkat dengan indikator titik biru.
- **In-App Auto-Updater:** Cek dan pasang pembaruan versi terbaru langsung dari dalam aplikasi tanpa perlu download manual lagi.

---

## Cara Install di HP Android

> **Kebutuhan Sistem:** Android 8.0 (Oreo / API 26) atau lebih baru.

1. Buka halaman rilis terbaru dari browser HP kamu:  
   👉 **[Download Latest Release](https://github.com/ilhamlii21/widget-collections/releases/latest)**
2. Gulir ke bagian **Assets**, lalu tap file **`widgetcollectionsvX.X.apk`** untuk mengunduh.
3. Buka file `.apk` yang selesai diunduh.
4. Jika muncul peringatan keamanan *"Install unknown apps"* / *"Sumber tidak dikenal"*, tap **Settings / Pengaturan** lalu aktifkan izin instalasi untuk browser yang kamu pakai.
5. Tap **Install**, tunggu selesai, lalu buka aplikasi **Widget Collections**.

---

## Cara Memasang Widget di Home Screen

1. Tekan & tahan area kosong di **Home Screen** HP kamu.
2. Pilih menu **Widgets** → cari **Widget Collections**.
3. Seret widget **Year Progress (1Y / 1M / 1W)** ke layar utama dan atur ukurannya sesuai selera.
4. Tap widget kapan saja untuk membuka aplikasi dan mengubah tampilan (*Grid Style*, *Invert Warna*, *Emoji Tanggal*, dll.).

---

## Cara Membaca Kalender Widget

- **Header Kiri (`2026 • Des ●`):** Menampilkan tahun dan bulan berjalan. Titik warna di kanan menunjukkan kode warna hari ini.
- **Header Kanan (`1/7  14/31  348/365`):**
  - `1/7` → Hari ke- dalam minggu ini (Senin = 1 sampai Minggu = 7).
  - `14/31` → Tanggal hari ini dari total hari di bulan berjalan.
  - `348/365` → Hari ke- dalam setahun (`366` pada tahun kabisat).
- **Kode Warna Blok Hari Ini (Senin – Minggu):**
  - 🟠 **Senin:** Oranye
  - 🟡 **Selasa:** Kuning
  - 🔵 **Rabu:** Biru Muda
  - 🟣 **Kamis:** Ungu
  - 🩷 **Jumat:** Pink
  - 🟢 **Sabtu & Minggu:** Hijau
- **Grid Kalender (365/366 Hari):**
  - **Lingkaran/Blok Berwarna:** Posisi tanggal **hari ini**.
  - **Angka/Titik Hijau:** Akhir pekan (Sabtu & Minggu).
  - **Abu-abu Terang vs Redup:** Membedakan hari yang belum lewat dan sudah lewat *(terbalik jika **Invert Warna** aktif)*.
  - **Titik Biru Kecil:** Tanggal yang memiliki jadwal dari **Kalender HP**.
  - **Emoji:** Tanggal spesial yang kamu tambahkan manual.
- **3 Progress Bar di Bawah:** Menampilkan persentase progres **Minggu** (baris 1), **Bulan** (baris 2), dan **Tahun** (baris 3). Jika mode **Sisa Waktu** aktif, hitungan berubah menjadi sisa hari.

---

## Cara Update ke Versi Terbaru

Setelah terpasang di HP (minimal v1.3), kamu tidak perlu membuka GitHub secara manual lagi:
1. Buka aplikasi **Widget Collections**.
2. Jika ada versi baru, banner **Update tersedia** akan muncul otomatis (atau tap tombol **Cek Update** di bagian bawah).
3. Tap **Update** untuk mengunduh dan memasang pembaruan langsung di HP.
