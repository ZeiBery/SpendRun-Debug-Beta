# SpendRun

> *"Latih Finansialmu, Kejar Kebebasanmu."*
> **SpendRun: Pace Your Money, Run Your Budget.**

![Version](https://img.shields.io/badge/Version-1.3.0-FFD43B?style=flat-square&labelColor=202124)
![Platform](https://img.shields.io/badge/Platform-Android%207.0%2B%20(API%2024)-16A36A?style=flat-square&labelColor=202124)
![Language](https://img.shields.io/badge/Language-Kotlin-4385E8?style=flat-square&labelColor=202124)
![UI](https://img.shields.io/badge/UI-Jetpack%20Compose%20M3-22252A?style=flat-square&labelColor=202124)
![Architecture](https://img.shields.io/badge/Offline--First-Room%20DB-F29936?style=flat-square&labelColor=202124)

---

## Tujuan Repositori

Repositori ini dibuat untuk mengembangkan dan mendistribusikan **SpendRun**, aplikasi Android pencatat keuangan pribadi dan pengelola anggaran (*personal finance & budget tracker*) berbasis **100% offline-first** dengan pendekatan desain **Sporty Minimalism**.

Tujuan utama proyek ini:
- **Disiplin Finansial Tanpa Ribet**: Membantu pengguna mencatat pemasukan/pengeluaran harian, memantau saldo global, dan menjaga ritme pengeluaran mingguan maupun bulanan.
- **Privasi Penuh di Perangkat**: Seluruh data transaksi disimpan secara lokal di perangkat (tanpa akun, tanpa pelacakan, tanpa server eksternal), dilengkapi fitur ekspor multi-format dan *backup/restore* terenkripsi lintas perangkat.
- **Akses Mudah ke APK**: Terintegrasi dengan **GitHub Actions** untuk membuild APK otomatis setiap ada pembaruan di branch `main`/`master` dan mempublikasikannya langsung ke halaman **GitHub Releases**, sehingga pengguna dapat mengunduh serta memasang aplikasi tanpa perlu komputer maupun Android Studio.

---

## Cara Mengunduh & Menginstal APK

### 1. Unduh APK dari GitHub Releases (Direkomendasikan)
1. Buka halaman **[Releases](../../releases)** pada repositori ini (atau langsung buka **[Rilis Terbaru](../../releases/latest)**).
2. Pada rilis paling atas, gulir ke bagian **Assets**.
3. Ketuk file **`SpendRun-debug.apk`** untuk mengunduhnya ke ponsel Android Anda.

*(Alternatif: Jika ingin mengunduh hasil build langsung dari workflow, buka tab **[Actions](../../actions)** → pilih workflow **Build Debug APK & Release** yang berstatus hijau → unduh artifact **`SpendRun-debug-apk`**.)*

### 2. Instal di Perangkat Android
1. Pastikan perangkat menjalankan **Android 7.0 (Nougat / API 24)** atau lebih baru.
2. Buka file **`SpendRun-debug.apk`** yang telah diunduh melalui File Manager atau notifikasi browser.
3. Jika muncul peringatan keamanan, izinkan **"Instal aplikasi dari sumber tidak dikenal" (*Install unknown apps*)** untuk browser/file manager yang Anda gunakan.
4. Ketuk **Install / Pasang**, lalu buka **SpendRun** setelah selesai.

---

## Cara Menggunakan Aplikasi

1. **Pengaturan Awal (Onboarding)**
   - Saat pertama kali membuka SpendRun, masukkan **Saldo Awal (*Opening Balance*)** Anda (boleh `0` atau nominal saat ini) dan pilih tema tampilan (**Light**, **Dark**, atau **System**).
   - Saldo Awal tidak dihitung sebagai transaksi pemasukan, melainkan sebagai dasar perhitungan *Global Balance*.

2. **Navigasi Utama (Tap & Swipe)**
   - Gunakan bilah navigasi bawah (*Bottom Navigation*) atau lakukan **geser layar ke kiri/kanan (*Horizontal Swipe*)** untuk berpindah di antara 4 halaman utama:
     `Dashboard ⇄ Transactions ⇄ Analytics ⇄ Settings`

3. **Mencatat Transaksi (`+`)**
   - Ketuk tombol kuning **`+`** di Dashboard atau Transactions.
   - Pilih tipe (**Expense** atau **Income**), masukkan nominal (format pemisah ribuan `.` otomatis atau pakai **Kalkulator Mini** bawaan), pilih tanggal, kategori, dan catatan opsional.

4. **Mengelola Riwayat Transaksi**
   - Transaksi dikelompokkan per tanggal dengan ringkasan pemasukan, pengeluaran, dan **saldo bersih harian**.
   - Ketuk header tanggal untuk membuka/menciutkan daftar, atau gunakan kolom pencarian, filter tipe/kategori, dan pengurutan (*Terbaru / Terlama*).
   - Ketuk item transaksi untuk melihat detail lengkap, atau gunakan menu aksi (**View**, **Edit**, **Duplicate**, **Delete**).

5. **Anggaran & Notifikasi**
   - Buka **Settings → Budget Management** untuk mengaktifkan batas anggaran **Mingguan** dan/atau **Bulanan** serta ambang peringatan (*threshold* default `80%`, rentang `25%–99%`).
   - Status anggaran ditampilkan secara jelas dengan ikon dan label: **Normal**, **Warning**, **Reached**, dan **Exceeded**.

6. **Ekspor Laporan & Backup Terenkripsi**
   - **Export Report**: Ekspor riwayat transaksi ke format **PDF**, **CSV**, **XLSX**, atau **JSON** untuk disimpan ke penyimpanan perangkat atau dibagikan.
   - **Backup & Restore**: Buat cadangan data terenkripsi dengan kata sandi (**AES-256-GCM**) agar dapat dipulihkan dengan aman meskipun berpindah perangkat.

---

## Informasi Versi

| Properti | Keterangan |
| :--- | :--- |
| **Nama Aplikasi** | SpendRun |
| **Versi Saat Ini** | `1.3.0` (`versionCode: 1`) |
| **Application ID** | `com.aistudio.spendrun.xkpqmv` |
| **Minimum Android** | Android 7.0 Nougat (API Level `24`) |
| **Target & Compile SDK** | Android API Level `36` (`android-36.1`) |

### Ringkasan Pembaruan v1.3.0
- **Launch Screen Dinamis**: Menampilkan wordmark SpendRun, tagline, serta nomor versi otomatis dari konfigurasi build sesuai tema tersimpan (tanpa jeda buatan).
- **Horizontal Swipe Navigation**: Navigasi geser horizontal antar-tab utama dengan pencegahan konflik gestur scroll/grafik dan sinkronisasi penuh ke Bottom Navigation.
- **UI/UX Sporty Minimalism**: Dukungan penuh Light Mode (`Soft Gray #F5F6F7` & `White`), Dark Mode (`#17191C` & `#22252A`), aksen `Sport Yellow #FFD43B`, dan border kartu yang konsisten.
- **Input & Aksesibilitas Lebih Nyaman**: Pemisah ribuan real-time (`1.000.000`) pada seluruh kolom nominal, tombol *Show/Hide Password* di Backup & Restore, serta ringkasan saldo bersih harian dan dialog detail transaksi.

---

## Teknologi & Bahasa Pemrograman

- **Bahasa Pemrograman**: Kotlin (`2.4.21`) + Java Compatibility `11`
- **Antarmuka (UI)**: Jetpack Compose (BOM `2024.09.00`), Material Design 3, Material Icons Extended, Font `Inter` & `Plus Jakarta Sans`
- **Arsitektur**: Clean Architecture (`domain`, `data`, `presentation`) + MVVM (`ViewModel`, `StateFlow`, `Kotlin Coroutines`)
- **Navigasi**: Jetpack Navigation Compose (`2.8.9`) + Compose `HorizontalPager`
- **Penyimpanan Lokal**: Room Database (`2.7.0`) dengan KSP (`2.3.5`)
- **Keamanan & Utilitas**:
  - Enkripsi Backup: `PBKDF2WithHmacSHA256` + `AES-256-GCM` + kompresi `GZIP`
  - Ekspor Dokumen Native: Android `PdfDocument` (PDF), `ZipOutputStream` OOXML (`.xlsx`), `JsonWriter` (JSON), dan `BufferedWriter` (CSV)
- **Build & Otomatisasi CI/CD**:
  - Gradle `9.3.1` (Kotlin DSL) & Android Gradle Plugin (`9.1.1`)
  - GitHub Actions workflow untuk build debug APK dan rilis otomatis ke GitHub Releases

---

## Struktur Proyek & Build untuk Developer

```text
├── .github/workflows/
│   └── build-debug-apk.yml          # Workflow GitHub Actions build & release APK
├── app/src/main/java/com/example/
│   ├── domain/                      # Model bisnis, interface repository, & use case
│   ├── data/                        # Room DB, DAO, export report, backup AES-GCM, notifikasi
│   ├── di/                          # AppContainer (manual dependency injection)
│   ├── presentation/                # Screen Compose, komponen UI, ViewModel, navigasi
│   └── ui/theme/                    # Palet warna, tipografi, bentuk, & SpendRunTheme
└── gradle/libs.versions.toml        # Version catalog dependensi
```

### Build & Uji Lokal (Opsional)
```bash
# Build Debug APK
gradle :app:assembleDebug

# Jalankan Unit Test JVM
gradle :app:testDebugUnitTest --tests "com.example.ExampleUnitTest"
```

*(Catatan: Untuk pengguna umum tanpa komputer/Android Studio, cukup unduh langsung **`SpendRun-debug.apk`** dari menu **[Releases](../../releases)**.)*
