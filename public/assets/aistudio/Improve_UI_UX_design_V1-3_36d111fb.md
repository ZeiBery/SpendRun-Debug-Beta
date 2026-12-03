SPENDRUN

UI/UX SPECIFICATION v1.3

Platform: Native Android
Design Direction: Sporty Minimalism
Version: 1.3
Status: UI/UX Refinement

---

1. DESIGN IDENTITY

1.1 Brand Philosophy

SpendRun menggabungkan konsep olahraga lari dengan pengelolaan keuangan.

Filosofi utama:

"Disiplin finansial seperti berlari. Konsistensi dan pengaturan kecepatan lebih penting daripada kecepatan sesaat."

Primary Tagline:
"Latih Finansialmu, Kejar Kebebasanmu."

Secondary Brand Statement:
"SpendRun: Pace Your Money, Run Your Budget."

1.2 Design Direction

Menggunakan pendekatan Sporty Minimalism.

Karakter desain:

- Modern dan minimalis.
- Sporty tanpa terlihat seperti aplikasi fitness.
- Bersih dan mudah dipahami.
- Memiliki hierarki visual yang jelas.
- Mengutamakan keterbacaan informasi keuangan.
- Tidak menggunakan dekorasi berlebihan.

Sport Yellow menjadi identitas utama, tetapi tidak digunakan sebagai background seluruh halaman.

---

2. DESIGN SYSTEM

2.1 Brand Colors

Fungsi| Nama| Hex
Primary Brand| Sport Yellow| #FFD43B
Primary Text| Charcoal| #202124
Income| Emerald| #16A36A
Expense| Coral Red| #E65353
Information| Blue| #4385E8
Warning| Orange| #F29936

2.2 Light Mode

Fungsi| Warna| Hex
Main Background| Soft Gray| #F5F6F7
Card Background| White| #FFFFFF
Primary Text| Charcoal| #202124
Secondary Text| Dark Gray| #62666B
Border/Divider| Light Gray| #E1E4E8
Primary Button| Sport Yellow| #FFD43B
Button Text| Charcoal| #202124

2.3 Dark Mode

Fungsi| Warna| Hex
Main Background| Dark| #17191C
Card Background| Dark Gray| #22252A
Elevated Surface| Charcoal Gray| #292D33
Primary Text| White Gray| #F5F5F5
Secondary Text| Gray| #A5A9AF
Border/Divider| Dark Border| #363A40
Primary Button| Sport Yellow| #FFD43B
Button Text| Charcoal| #202124

2.4 Color Usage Rules

1. Sport Yellow digunakan sebagai aksen brand dan komponen interaktif utama.
2. Sport Yellow tidak digunakan sebagai warna teks pada background terang.
3. Teks di atas Sport Yellow harus menggunakan Charcoal.
4. Light Mode menggunakan Soft Gray sebagai background dan White sebagai card.
5. Dark Mode menggunakan background gelap dan card yang sedikit lebih terang.
6. Income menggunakan Emerald.
7. Expense menggunakan Coral Red.
8. Status tidak boleh dibedakan hanya melalui warna.
9. Kontras teks dan background harus memadai.

2.5 Typography

Font utama: Inter.

Alternatif: Plus Jakarta Sans.

Elemen| Ukuran
Global Balance| 30–34sp
Page Title| 24sp
Section Title| 18sp
Body| 14–16sp
Caption| 12sp

2.6 Iconography

Menggunakan Material Symbols Rounded.

Ikon harus sederhana, konsisten, dan mudah dikenali.

2.7 Spacing

Sistem kelipatan 4dp:

4, 8, 12, 16, 20, 24, dan 32dp.

2.8 Component Radius

Komponen| Radius
Large Card| 20dp
Standard Card| 16dp
Button| 14dp
Input| 12dp
Chip| 8dp

2.9 Elevation and Borders

- Gunakan elevasi ringan jika diperlukan.
- Hindari shadow terlalu tebal.
- Gunakan border halus.
- Jangan mengandalkan shadow sebagai satu-satunya pembeda card dan background.

---

3. LAUNCH SCREEN

3.1 Purpose

Launch Screen menjadi tampilan awal SpendRun ketika pengguna membuka aplikasi dan memulai sesi baru.

Tujuan:

- Memperkuat identitas brand.
- Memberikan kesan aplikasi yang profesional.
- Menampilkan tagline SpendRun.
- Menampilkan versi aplikasi.

3.2 Layout

Launch Screen menggunakan komposisi tipografi minimalis.

Elemen:

SpendRun

"Latih Finansialmu,
Kejar Kebebasanmu."

Version 1.3.0

Komposisi:

- Logo atau wordmark SpendRun berada di area tengah.
- Tagline ditampilkan di bawah wordmark.
- Versi aplikasi berada di bagian bawah layar.
- Tidak menampilkan tombol atau interaksi pengguna.

3.3 Visual Style

Light Mode:

- Background: White atau Soft Gray.
- Wordmark: Charcoal.
- Tagline: Charcoal.
- Sport Yellow digunakan sebagai aksen tipografi atau elemen dekoratif kecil.
- Version text: Secondary Text.

Dark Mode:

- Background: #17191C.
- Wordmark: #F5F5F5.
- Tagline: #F5F5F5.
- Sport Yellow sebagai aksen.
- Version text: #A5A9AF.

Launch Screen harus mengikuti tema aplikasi yang tersimpan.

3.4 Animation

Animasi opsional dan sederhana.

Rekomendasi:

- Fade-in tipografi.
- Durasi animasi singkat.
- Tidak menggunakan animasi kompleks.
- Tidak menggunakan loading bar palsu.

3.5 Display Rules

Launch Screen ditampilkan ketika:

- Aplikasi baru dibuka dari kondisi tertutup.
- Pengguna memulai sesi aplikasi baru.

Launch Screen tidak perlu ditampilkan ulang ketika:

- Pengguna berpindah antar-tab.
- Pengguna kembali dari halaman Settings ke Dashboard.
- Aplikasi hanya berpindah ke background dan kembali ke foreground, selama sesi masih aktif.

3.6 Loading Behavior

Launch Screen tidak boleh menciptakan waktu tunggu buatan.

Ketentuan:

- Tampilkan selama aplikasi melakukan inisialisasi yang diperlukan.
- Jika inisialisasi selesai cepat, lanjutkan ke halaman utama tanpa menahan pengguna.
- Jika inisialisasi memerlukan waktu, Launch Screen tetap dapat ditampilkan selama proses berlangsung.
- Jangan menggunakan timer statis hanya untuk membuat splash screen terlihat lebih lama.

3.7 Version Display

Format versi:

"Version X.Y.Z"

Contoh:

"Version 1.3.0"

Versi harus mengambil nilai dari version name aplikasi Android, bukan ditulis statis di layout.

Dengan demikian, versi pada Launch Screen akan berubah sesuai versi build aplikasi.

---

4. NAVIGATION STRUCTURE

4.1 Main Navigation

SpendRun menggunakan Bottom Navigation dengan empat menu utama:

1. Dashboard.
2. Transactions.
3. Analytics.
4. Settings.

Bottom Navigation tetap dipertahankan sebagai navigasi utama.

4.2 Horizontal Swipe Navigation

Fitur baru: pengguna dapat berpindah antarhalaman utama menggunakan gesture swipe horizontal.

Urutan navigasi:

Dashboard ⇄ Transactions ⇄ Analytics ⇄ Settings

Aturan gesture:

Gesture| Navigasi
Swipe Left pada Dashboard| Transactions
Swipe Left pada Transactions| Analytics
Swipe Left pada Analytics| Settings
Swipe Right pada Settings| Analytics
Swipe Right pada Analytics| Transactions
Swipe Right pada Transactions| Dashboard

4.3 Navigation Boundaries

Ketentuan:

- Dashboard merupakan halaman paling kiri.
- Settings merupakan halaman paling kanan.
- Swipe melewati batas halaman tidak melakukan navigasi.
- Tidak ada loop dari Settings kembali ke Dashboard melalui swipe.
- Tidak ada loop dari Dashboard menuju Settings melalui swipe.

4.4 Synchronization

Ketika pengguna melakukan swipe:

- Halaman aktif berubah.
- Bottom Navigation memperbarui indikator menu aktif.
- Data halaman diperbarui sesuai kebutuhan.
- Status tab harus konsisten dengan halaman yang sedang ditampilkan.

Ketika pengguna mengetuk Bottom Navigation:

- Halaman berpindah ke tab yang dipilih.
- Status halaman aktif diperbarui.
- Gesture swipe tetap tersedia.

4.5 Gesture Conflict Prevention

Gesture horizontal tidak boleh mengganggu:

- Scroll vertikal.
- Search field.
- Input angka.
- Slider budget.
- Grafik Analytics.
- Komponen yang memiliki interaksi horizontal.
- Dialog atau modal.

Aturan:

- Gesture navigasi hanya aktif pada area konten utama yang tidak memiliki interaksi horizontal lain.
- Gesture tidak aktif ketika dialog atau modal sedang terbuka.
- Scroll vertikal harus tetap menjadi interaksi utama pada daftar panjang.
- Sistem harus membedakan arah gesture sebelum melakukan navigasi.
- Gesture navigasi tidak boleh mengambil alih interaksi pengguna yang sedang mengoperasikan grafik atau slider.

4.6 Navigation Animation

Animasi perpindahan halaman:

- Menggunakan transisi horizontal sederhana.
- Durasi singkat.
- Tidak menggunakan efek berlebihan.
- Arah transisi mengikuti arah navigasi.

Swipe Left:
Halaman berikutnya masuk dari kanan.

Swipe Right:
Halaman sebelumnya masuk dari kiri.

Animasi dapat dinonaktifkan atau disederhanakan ketika perangkat menggunakan pengaturan Reduce Motion.

---

5. DASHBOARD

5.1 Purpose

Dashboard menjadi halaman utama yang memberikan gambaran kondisi keuangan pengguna.

5.2 Main Background

Light Mode:

- Background: #F5F6F7.
- Card: #FFFFFF.

Dark Mode:

- Background: #17191C.
- Card: #22252A.

5.3 Header

Menampilkan:

- Nama aplikasi SpendRun.
- Informasi tanggal atau periode.
- Tagline hanya jika dibutuhkan untuk branding.

Tagline tidak perlu ditampilkan berulang kali jika menyebabkan halaman terlalu padat.

5.4 Global Balance Card

Desain Global Balance Card dipertahankan karena sudah dinilai baik pada demo aplikasi.

Karakter:

- Background Charcoal atau Dark Gray.
- Teks utama putih.
- Sport Yellow sebagai aksen.
- Nominal saldo menjadi informasi paling menonjol.

Menampilkan:

- Global Balance.
- Saldo keseluruhan.
- Opening Balance sebagai informasi pendukung.

Rumus:

Opening Balance + Total Income - Total Expense.

Saldo dapat bernilai positif, nol, atau negatif.

5.5 Income and Expense Summary

Menampilkan:

- Total pemasukan.
- Total pengeluaran.

Pemasukan menggunakan Emerald.

Pengeluaran menggunakan Coral Red.

5.6 Budget Overview

Jika fitur anggaran aktif, tampilkan:

- Anggaran mingguan.
- Anggaran bulanan.
- Total pengeluaran.
- Persentase penggunaan.
- Status anggaran.

5.7 Recent Transactions

Menampilkan transaksi terbaru.

Setiap transaksi menampilkan:

- Ikon transaksi.
- Deskripsi.
- Kategori.
- Tanggal.
- Nominal.

5.8 Floating Action Button

Tombol tambah transaksi menggunakan Sport Yellow.

- Ikon plus menggunakan Charcoal.
- Ukuran area sentuh nyaman.
- Posisi konsisten.
- Tidak menghalangi konten.

---

6. TRANSACTIONS

6.1 Purpose

Halaman Transactions digunakan untuk melihat, mencari, menyaring, dan mengelola transaksi.

6.2 Date-Based Grouping

Pengelompokan transaksi berdasarkan tanggal tetap dipertahankan.

Setiap kelompok tanggal menampilkan:

- Tanggal.
- Hari.
- Total pemasukan.
- Total pengeluaran.
- Detail transaksi individual.

Tanggal terbaru ditampilkan paling atas.

6.3 Daily Summary

Total pemasukan harian:

Jumlah seluruh transaksi INCOME pada tanggal tersebut.

Total pengeluaran harian:

Jumlah seluruh transaksi EXPENSE pada tanggal tersebut.

Saldo bersih harian:

Total pemasukan harian - Total pengeluaran harian.

Saldo bersih harian tidak menggantikan Global Balance.

6.4 Individual Transaction Item

Setiap transaksi tetap ditampilkan secara terpisah.

Informasi:

- Kategori.
- Deskripsi.
- Nominal.
- Indikator tipe transaksi.

Tindakan:

- View.
- Edit.
- Duplicate.
- Delete.

6.5 Expand and Collapse

Setiap kelompok tanggal dapat dibuka atau diciutkan.

Ketika diciutkan:

- Ringkasan pemasukan tetap terlihat.
- Ringkasan pengeluaran tetap terlihat.
- Detail transaksi disembunyikan.

Default: kelompok tanggal terbuka.

6.6 Search, Filter, and Sort

Fitur yang sudah berjalan optimal dipertahankan.

Search:

- Deskripsi.
- Kategori.
- Nominal.

Filter:

- Semua.
- Income.
- Expense.
- Category.

Sort:

- Terbaru.
- Terlama.

Hasil pencarian dan filter tetap dikelompokkan berdasarkan tanggal.

Ringkasan tanggal dihitung berdasarkan transaksi yang tampil setelah filter diterapkan.

---

7. ADD TRANSACTION

7.1 Form Components

Urutan komponen:

1. Transaction Type.
2. Amount.
3. Date.
4. Category.
5. Description.
6. Save Button.

7.2 Amount Input

Fitur Real-Time Thousand Separator.

Contoh:

Input:
"1000000"

Tampilan:
"1.000.000"

Ketentuan:

- Separator menggunakan titik sesuai format Rupiah Indonesia.
- Formatter bekerja secara real-time.
- Cursor tidak boleh melompat secara tidak wajar.
- Input menggunakan numeric keyboard.
- Nilai harus lebih besar dari nol.
- Nilai yang disimpan di database berupa integer/Long.
- Separator hanya digunakan pada tampilan input.

7.3 Date Input

- Default menggunakan tanggal perangkat saat ini.
- Pengguna dapat memilih tanggal historis.

7.4 Category Input

Kategori harus sesuai dengan jenis transaksi.

7.5 Description

Opsional.

7.6 Save Action

- Validasi sebelum menyimpan.
- Tampilkan indikator proses.
- Hindari penyimpanan ganda.
- Perbarui Dashboard, Transactions, Analytics, dan Budget setelah penyimpanan berhasil.

---

8. ANALYTICS

8.1 Purpose

Menyediakan gambaran pola pemasukan dan pengeluaran.

Fitur Analytics yang telah berjalan optimal dipertahankan.

8.2 Period Selection

Pilihan:

- Daily.
- Weekly.
- Monthly.
- Yearly.

8.3 Summary

Menampilkan:

- Total pemasukan.
- Total pengeluaran.
- Selisih pemasukan dan pengeluaran.

8.4 Charts

Donut Chart:

- Distribusi pengeluaran berdasarkan kategori.

Bar Chart:

- Perbandingan pemasukan dan pengeluaran.

Category Progress:

- Proporsi pengeluaran setiap kategori.

8.5 Visual Design

- Card menggunakan sistem warna Light/Dark Mode.
- Grafik menggunakan warna konsisten.
- Sport Yellow digunakan sebagai aksen grafik.
- Teks grafik harus memiliki kontras memadai.
- Empty state ditampilkan ketika tidak ada data.

---

9. BUDGET MANAGEMENT

9.1 Purpose

Membantu pengguna mengontrol pengeluaran mingguan dan bulanan.

Fitur Budget Management yang sudah berjalan optimal dipertahankan.

9.2 Components

Menampilkan:

- Batas anggaran.
- Total pengeluaran.
- Sisa anggaran.
- Persentase penggunaan.
- Status.

9.3 Budget Amount Input

Tambahkan Real-Time Thousand Separator.

Contoh:

Input:
"1500000"

Tampilan:
"1.500.000"

Ketentuan:

- Menggunakan format Rupiah Indonesia.
- Numeric keyboard.
- Separator hanya untuk tampilan.
- Nilai disimpan sebagai integer/Long.
- Validasi nominal tetap diterapkan.

9.4 Budget Status

Penggunaan| Status
Di bawah threshold| Normal
Threshold sampai kurang dari 100%| Warning
Tepat 100%| Reached
Lebih dari 100%| Exceeded

Threshold default: 80%.

Batas pengaturan:

- Minimum 25%.
- Maksimum 99%.

---

10. SETTINGS

10.1 Components

Settings terdiri dari:

- Theme Application.
- Opening Balance.
- Category Management.
- Budget Management.
- Export Report.
- Backup & Restore.

Fitur yang sudah berjalan optimal tetap dipertahankan.

10.2 Opening Balance

Tambahkan Real-Time Thousand Separator.

Contoh:

Input:
"1000000"

Tampilan:
"1.000.000"

Ketentuan:

- Nilai minimum nol.
- Opening Balance tidak dicatat sebagai transaksi pemasukan.
- Perubahan Opening Balance memperbarui Global Balance.
- Nilai database tetap berupa integer/Long.

10.3 Category Management

Pengguna dapat:

- Menambahkan kategori.
- Mengedit kategori.
- Menghapus kategori.

Batas:

- Expense maksimum 20.
- Income maksimum 15.

Jika kategori dihapus dan memiliki transaksi terkait, transaksi dialihkan ke kategori Unknown.

10.4 Theme Application

Pilihan:

- Light.
- Dark.
- System.

Tema harus diterapkan secara konsisten pada seluruh halaman, Launch Screen, dan dialog.

10.5 Export Report

Fitur yang sudah berjalan optimal dipertahankan.

Format:

- PDF.
- CSV.
- XLSX.
- JSON.

---

11. BACKUP & RESTORE

11.1 Purpose

Menyediakan backup dan restore data lokal.

Fitur backup dan restore yang sudah berjalan optimal tetap dipertahankan.

11.2 Password Input

Tambahkan Show/Hide Password.

Ketentuan:

- Default password disamarkan.
- Ikon mata menampilkan password ketika ditekan.
- Ikon mata kembali menyamarkan password ketika ditekan ulang.
- Password tidak boleh tersimpan sebagai plaintext.
- Visibility toggle hanya mengubah visibilitas pada UI.
- Validasi password tetap diterapkan.

11.3 Visual Design

Light Mode:

- Background Soft Gray.
- Card White.
- Teks Charcoal.
- Tombol utama Sport Yellow dengan teks Charcoal.

Dark Mode:

- Background Dark.
- Card Dark Gray.
- Teks White Gray.
- Tombol utama Sport Yellow dengan teks Charcoal.

---

12. DIALOG AND INPUT DESIGN

12.1 Dialog

- Background mengikuti theme.
- Teks utama menggunakan warna teks utama.
- Teks sekunder menggunakan warna teks sekunder.
- Tombol utama menggunakan Sport Yellow.
- Teks tombol utama menggunakan Charcoal.
- Tombol sekunder menggunakan warna netral.

12.2 Input Fields

- Border harus terlihat jelas.
- Label tidak boleh menggunakan warna kuning terang pada background terang.
- Focus state dapat menggunakan Sport Yellow.
- Input text harus memiliki kontras memadai.
- Placeholder harus mudah dibaca.
- Numeric input menggunakan separator ribuan.

12.3 Password Fields

- Default masked.
- Visibility toggle tersedia.
- Area sentuh nyaman.
- Fokus input tidak hilang ketika visibility diubah.

---

13. LOADING, EMPTY, AND ERROR STATES

13.1 Loading State

Gunakan indikator loading sederhana.

Hindari animasi berlebihan.

13.2 Empty State

Setiap halaman tanpa data memberikan penjelasan singkat dan tindakan relevan.

13.3 Error State

Pesan kesalahan harus:

- Menggunakan bahasa sederhana.
- Menjelaskan masalah secara singkat.
- Memberikan tindakan yang dapat dilakukan pengguna.
- Tidak menampilkan pesan teknis database kepada pengguna umum.

---

14. ACCESSIBILITY

- Kontras teks dan background harus memadai.
- Nominal transaksi harus mudah dibaca.
- Warna bukan satu-satunya pembeda.
- Gunakan tanda plus/minus atau ikon pendukung.
- Area sentuh nyaman.
- Layout tetap terbaca pada ukuran layar Android berbeda.
- Teks tidak boleh terpotong ketika ukuran font diperbesar.
- Gesture swipe harus memiliki alternatif melalui Bottom Navigation.

---

15. PERFORMANCE

- Hindari animasi berlebihan.
- Gunakan pemuatan data secara efisien.
- Daftar transaksi mendukung pemuatan bertahap.
- Penghitungan ringkasan tidak boleh menghambat tampilan.
- Perubahan transaksi segera tercermin pada ringkasan.
- Core features tetap dapat digunakan secara offline.
- Gesture navigation tidak boleh menambah beban pemrosesan yang signifikan.

---

16. DESIGN PRINCIPLES

1. Simplicity over Complexity.
2. Readability over Decoration.
3. Consistency over Variety.
4. Speed over Unnecessary Animation.
5. Useful Information over Visual Clutter.
6. Financial Clarity over Gamification.
7. Brand Identity over Brand Color Dominance.
8. Gesture Convenience without Interaction Conflicts.

---

17. VERSION 1.3 CHANGELOG

Perubahan dari UI/UX Specification v1.2:

Launch Screen

- Menambahkan Launch Screen ketika aplikasi memulai sesi baru.
- Menampilkan wordmark SpendRun.
- Menampilkan tagline "Latih Finansialmu, Kejar Kebebasanmu."
- Menampilkan versi aplikasi.
- Menetapkan versi berasal dari Android version name.
- Menambahkan animasi fade-in sederhana sebagai opsi.
- Menetapkan Launch Screen mengikuti tema aplikasi.
- Mencegah loading screen menahan pengguna dengan durasi buatan.
- Tidak menampilkan Launch Screen ulang ketika pengguna berpindah tab atau kembali dari background dalam sesi aktif.

Horizontal Swipe Navigation

- Menambahkan navigasi swipe kiri dan kanan antarhalaman utama.
- Urutan navigasi Dashboard, Transactions, Analytics, Settings.
- Menetapkan aturan navigasi batas halaman.
- Menyinkronkan swipe navigation dengan Bottom Navigation.
- Menambahkan animasi transisi horizontal sederhana.
- Menetapkan pencegahan konflik gesture dengan scroll, grafik, slider, dan dialog.
- Mempertahankan Bottom Navigation sebagai alternatif navigasi utama.

Retained from v1.2

- Sport Yellow sebagai warna brand dan aksen.
- Light Mode, Dark Mode, dan System Mode.
- Background Soft Gray pada Light Mode.
- Background Dark pada Dark Mode.
- Real-Time Thousand Separator.
- Show/Hide Password.
- Date-Based Grouping.
- Seluruh fitur Dashboard, Transactions, Analytics, Settings, Budget Management, Export, Backup, dan Restore yang sudah berjalan optimal.

Status: UI/UX Specification v1.3