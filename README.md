# FleetTrack — Aplikasi Android Logistik & Manajemen Armada

Final Project Mata Kuliah **Pengembangan Aplikasi Mobile (PAM) 2026**  
Penyusun: **Al-Bukhari Insan Kamil** — Universitas Muhammadiyah Yogyakarta  
Repository Android: `0270_FleetTrack`  
Repository Backend API (Terpisah): `0270_API_FleetTrack` *(Node.js + Express.js + Sequelize ORM + PostgreSQL Supabase + Vercel)*

FleetTrack adalah aplikasi Android native berbasis **Kotlin & Jetpack Compose (Material 3)** dengan arsitektur **MVVM** untuk membantu operasional perusahaan ekspedisi skala kecil (5–15 unit truk). Aplikasi ini mendukung **Role-Based UI** (`dispatcher` dan `driver`), berkomunikasi langsung dengan REST API produksi di Vercel, serta memanfaatkan penyimpanan internal perangkat (`Context.filesDir`) untuk Galeri Struk Lokal & ekspor rekap `.txt`/`.csv` **tanpa menggunakan Room Database maupun XML View layout**.

---

## Tautan Layanan Backend (Produksi Live)

| Layanan | Tautan |
| --- | --- |
| **Live Production API (Vercel)** | https://fleettrack-api-rho.vercel.app |
| **Health Check Live** | https://fleettrack-api-rho.vercel.app/api/health |
| **Dokumentasi Interaktif Swagger UI** | https://fleettrack-api-rho.vercel.app/api-docs |
| **Raw OpenAPI 3.0 Spec (JSON)** | https://fleettrack-api-rho.vercel.app/api-docs.json |

---

## 1. Arsitektur & Teknologi

| Komponen | Teknologi |
| --- | --- |
| Aplikasi Mobile | Kotlin, 100% Jetpack Compose (Material 3), Navigation Compose (1 `NavHost`: Auth Graph & Main Graph) |
| Arsitektur | MVVM (`ViewModel` + `StateFlow` + `UiState`: `Idle`, `Loading`, `Success`, `Error`) |
| Networking | Retrofit2 + Converter Gson + OkHttp (`AuthInterceptor` JWT & `TokenAuthenticator` Auto-Refresh `401`) |
| Penyimpanan Sesi | Preferences DataStore (`access_token`, `refresh_token`, `role`, `user_name`, `user_email`) |
| Media & Penyimpanan Lokal | Coil Compose, `FileProvider` (`TakePicture` kamera & galeri), kompresi foto struk `< 4 MB` ke `filesDir/struk/` & ekspor rekap `.txt`/`.csv` ke `filesDir/rekap/` *(tanpa Room Database)* |
| Backend API (Repo Terpisah) | `0270_API_FleetTrack` — Express.js, PostgreSQL (Supabase), Sequelize ORM, JWT, Supabase Storage, Swagger `/api-docs`, format respons `{ status, message, data }` |

> **Konfigurasi Gradle:** AGP `9.4.1`, Kotlin `2.2.10`, Compose BOM `2026.02.01`, `minSdk = 24`, `targetSdk = 37`, `compileSdk = 37`, Java `11`.

---

## 2. Peran Pengguna & Navigasi (Sesuai SRS v0.5)

- **`dispatcher` (Admin Logistik):** Akses penuh CRUDS armada kendaraan, order pengiriman, penugasan armada, jadwal servis, verifikasi biaya operasional (`disetujui`/`ditolak`), dashboard rekap keseluruhan, serta ekspor & baca laporan lokal.
- **`driver` (Supir):** Melihat unit & order yang ditugaskan (*read-only* armada & kelayakan servis), memperbarui status pengiriman (`menunggu -> dalam_perjalanan -> terkirim`) dan status jalan penugasan (`dijadwalkan -> aktif -> selesai`), mencatat biaya operasional (BBM, tol, parkir/retribusi, lainnya) beserta upload multipart foto struk, serta melihat arsip file lokal offline.
- **11 Rute Utama dalam 1 `NavHost` (`FleetTrackNavHost` — 0 Placeholder):**
  - **Auth Graph:** `splash`, `login`, `register`
  - **Main Graph:** `dashboard`, `armada_list` (`armada_form/{id?}`, `armada_detail/{id}`), `pengiriman_list` (`pengiriman_form/{id?}`, `pengiriman_detail/{id}`), `penugasan_list` (`penugasan_form/{id?}`, `penugasan_detail/{id}`), `biaya_list/{penugasanId?}` (`biaya_form/{id?}`, `biaya_detail/{id}`), `servis_list` (`servis_form/{id?}`), `arsip_file_lokal`, `profile`.

---

## 3. Checklist 8 Fitur SRS FleetTrack

| No | Fitur Utama | Kode SRS | Prioritas | Jenis | Status Mobile |
| --- | --- | --- | --- | --- | --- |
| 1 | Autentikasi & Manajemen Sesi (Register, Login, JWT Auto-Refresh 401, Logout, Splash, Profile) | `REQ-AUTH-1..8` | High | Auth & Session | [x] Selesai |
| 2 | Dashboard Ringkasan (Adaptif per Role & Bottom Navigation) | `REQ-DSH-1..3` | Medium | Dashboard | [x] Selesai |
| 3 | Manajemen Armada Kendaraan (`kendaraan`) | `REQ-ARM-1..5` | High | CRUDS | [x] Selesai |
| 4 | Manajemen Order Pengiriman (`pengiriman`) | `REQ-PGR-1..6` | High | CRUDS | [x] Selesai |
| 5 | Manajemen Penugasan Armada (`penugasan_armada`) | `REQ-TGS-1..5` | High | CRUDS | [x] Selesai |
| 6 | Pencatatan Biaya Operasional — BBM & Tol + Upload Multipart Foto Struk (`log_biaya_operasional`) | `REQ-BYA-1..6` | High | CRUDS + Multipart | [x] Selesai |
| 7 | Jadwal Servis Berkala (`jadwal_servis`) | `REQ-SRV-1..5` | Medium | CRUDS | [x] Selesai |
| 8 | Penyimpanan File Lokal (`filesDir/struk/`, Ekspor `.txt`/`.csv`, Layar `arsip_file_lokal`) | `REQ-FIL-1..4` | High | Local Storage | [x] Selesai |

---

## 4. Progress Mingguan (Weekly Progress)

> Linimasa progres di bawah ini direkonstruksi secara riil dari riwayat `git commit` pada repositori `0270_FleetTrack` (Pertemuan 9–16).

### 🗓️ Minggu 1 / Pertemuan 9 (22–25 Desember 2026)
- **Inisialisasi Proyek Android Jetpack Compose** (`12a7007`, `9390f71`, `0105027`): setup awal proyek Android Compose (Material 3), Gradle Kotlin DSL, `libs.versions.toml`, `README.md` awal, penyelarasan arsitektur dua repo (`0270_FleetTrack` & `0270_API_FleetTrack`), serta pembersihan `.gitignore`.
- **Fondasi Arsitektur MVVM, Networking JWT & Navigasi** (`3fbeddf`, `505cece`): implementasi `UiState`, `TokenManager` (Preferences DataStore), `ApiResponse`, `AuthInterceptor`, `TokenAuthenticator` (auto-refresh `401`), `RetrofitClient`, serta 1 `NavHost` (`FleetTrackNavHost`) dengan Auth Graph & Main Graph sesuai 11 rute SRS.

### 🗓️ Minggu 2 / Pertemuan 10 (26–27 Desember 2026)
- **Integrasi Backend Live Vercel & Data Layer Auth/Dashboard** (`78e52b8`): konfigurasi `BASE_URL` Retrofit ke `https://fleettrack-api-rho.vercel.app/api/`, utilitas parser error `ApiErrorUtils`, serta DTO, Retrofit API, dan Repository untuk Autentikasi & Dashboard.
- **Fitur 1 Autentikasi & Fitur 2 Dashboard Adaptif** (`d3510dd`, `63b6e26`, `03624c9`, `85f8d60`): implementasi `AuthViewModel`, layar `Splash`, `Login`, `Register`, `Profile` (badge peran + konfirmasi Logout), `DashboardViewModel`, `DashboardScreen` adaptif per role, dan `FleetTrackBottomBar` di `FleetTrackNavHost`.

### 🗓️ Minggu 3 / Pertemuan 11 (28 Desember 2026)
- **Utilitas Format & Fitur 3 Manajemen Armada Kendaraan (CRUDS)** (`28298ff`, `094b1a4`, `35b5db6`): penambahan helper format angka/berat/odometer/tanggal di `FormatUtils`, layer DTO/API/Repository `kendaraan`, `ArmadaViewModel` (search debounce `350 ms`, filter chip status, validasi duplikat `409`), serta `ArmadaListScreen`, `ArmadaDetailScreen`, dan `ArmadaFormScreen` (Role-Based UI + `AlertDialog` hapus).

### 🗓️ Minggu 4 / Pertemuan 12 (28 Desember 2026)
- **Fitur 4 Manajemen Order Pengiriman (CRUDS) & Integrasi Navigasi** (`847b7eb`, `2bef483`, `7756ffb`): layer DTO/API/Repository `pengiriman` (termasuk `UpdateStatusPengirimanRequestDto` khusus Driver), `PengirimanViewModel`, layar `PengirimanListScreen`, `PengirimanDetailScreen` (aksi cepat Driver `menunggu -> dalam_perjalanan -> terkirim`), `PengirimanFormScreen` (auto-generate resi + `DatePicker`), serta penghubungan 6 rute armada & pengiriman di `FleetTrackNavHost`.

### 🗓️ Minggu 5 / Pertemuan 13 (29 Desember 2026)
- **Fitur 5 Manajemen Penugasan Armada (CRUDS)** (`7848462`, `68cc5b8`, `eccbc6b`): penambahan `formatDateTimeDisplay` & label status `proses`, layer DTO/API/Repository `penugasan` + helper `GET /api/auth/drivers`, `PenugasanViewModel` (pemuatan paralel dropdown Order/Armada `tersedia`/Driver), serta `PenugasanListScreen`, `PenugasanDetailScreen` (aksi cepat Driver `Mulai Jalan`/`Selesai Jalan` & shortcut ke `biaya_list`), dan `PenugasanFormScreen`.

### 🗓️ Minggu 6 / Pertemuan 14 (29 Desember 2026)
- **Fitur 7 Jadwal Servis Berkala (CRUDS) & Integrasi Navigasi** (`07fcd3f`, `a1829d3`, `d38436e`): layer DTO/API/Repository `servis`, `ServisViewModel`, `ServisListScreen` (transisi berurutan `dijadwalkan -> proses -> selesai` & mode *read-only* kelayakan unit bagi Driver), `ServisFormScreen`, serta penghubungan rute penugasan & servis di `FleetTrackNavHost`.

### 🗓️ Minggu 7 / Pertemuan 15 (29 Desember 2026)
- **Fitur 6 Pencatatan Biaya Operasional (CRUDS + Multipart Foto Struk)** (`80198eb`, `6dc85c4`, `ff2dc7e`, `9c69403`): konfigurasi izin `CAMERA` & `FileProvider`, `LocalFileManager` (kompresi JPEG `< 4 MB` ke `filesDir/struk/` & ekspor `.txt`/`.csv` ke `filesDir/rekap/`), layer DTO/API `@Multipart` (`foto_struk`) & Repository biaya, serta `BiayaViewModel`, `BiayaListScreen` (ringkasan selisih uang jalan), `BiayaDetailScreen` (pratinjau Coil & verifikasi Dispatcher `disetujui`/`ditolak`), dan `BiayaFormScreen` (kamera/galeri + edit status `pending`).

### 🗓️ Minggu 8 / Pertemuan 16 (29 Desember 2026)
- **Fitur 8 Penyimpanan File Lokal (`arsip_file_lokal`) & Penyelesaian 11 Rute** (`8003840`, `a6e87a6`, `0168529`): tombol **Simpan Rekap ke Perangkat (`.txt`/`.csv`)** di `PenugasanDetailScreen`, implementasi `ArsipViewModel` & `ArsipFileLokalScreen` (Tab Rekap Laporan dengan pembaca teks langsung & Tab Galeri Struk Lokal offline via Coil), penghubungan seluruh rute tersisa di `FleetTrackNavHost` serta penghapusan `PlaceholderScreen` (0 placeholder).
- **Audit Kepatuhan PAM 2026, Verifikasi Build APK & Dokumentasi Akhir** *(siap commit final)*: verifikasi 0 Room Database, 0 XML View layout, lulus build `:app:assembleDebug`, dan pembaruan `README.md` final berbasis hash riil (mencapai ≥30 commit).

---

## 5. Cara Menjalankan & Alur Pengujian Aplikasi

### Menjalankan di Android Studio / Perangkat
1. Clone repositori `0270_FleetTrack` dan buka folder proyek di **Android Studio** (terbaru, mendukung AGP `9.4.1` / JDK 17+).
2. Lakukan **Gradle Sync**. Tidak diperlukan konfigurasi server lokal karena `RetrofitClient.BASE_URL` sudah langsung terhubung ke backend produksi:
   `https://fleettrack-api-rho.vercel.app/api/`
3. Jalankan pada Emulator atau perangkat Android (minimal **Android 7.0 / API 24**), atau build APK Debug via terminal:
   ```bash
   ./gradlew :app:assembleDebug
   ```

### Alur Uji 2 Peran (`dispatcher` & `driver`) & Uji Offline File Lokal
1. **Registrasi / Login Akun:**
   - Buka layar **Daftar** dari halaman Login untuk membuat akun baru dengan peran **`Dispatcher`** dan satu akun lagi dengan peran **`Driver`** (atau gunakan akun terdaftar di database produksi).
2. **Alur Uji `Dispatcher`:**
   - Cek **Dashboard** (rekap armada, order aktif, total biaya) & Bottom Navigation (*Beranda, Armada, Order, Tugas, Profil*).
   - Tambah/Edit/Cari/Hapus data di **Armada** (coba duplikat `plat_nomor` untuk verifikasi error `409`), **Order** (kosongkan `nomor_resi` untuk auto-generate), **Tugas** (pilih order + armada `tersedia` + driver), dan **Servis** (uji transisi `Dijadwalkan → Proses → Selesai` yang menyinkronkan status armada).
   - Buka **Biaya Operasional** untuk memeriksa foto struk & klik **Setujui** / **Tolak**, lalu cek kartu **Ringkasan Uang Jalan** (`Uang Jalan Awal`, `Total Terpakai`, `Selisih`).
3. **Alur Uji `Driver`:**
   - Logout dari tab **Profil**, lalu login dengan akun **Driver**.
   - Cek Bottom Navigation berubah adaptif (*Beranda, Tugas, Biaya, Arsip, Profil*).
   - Buka **Tugas** → tekan **Mulai Jalan (Aktif)** → buka **Order** → perbarui status **Mulai Pengantaran (`dalam_perjalanan`)** → **Tandai Terkirim (`terkirim`)** → kembali ke **Tugas** → **Selesai Jalan (`selesai`)**.
   - Buka tab **Biaya** → **Catat Biaya** → lampirkan foto struk dari **Kamera** atau **Galeri** → simpan (otomatis terkompresi `< 4 MB`, terunggah ke Supabase Storage, dan tersimpan salinannya di `filesDir/struk/`).
4. **Alur Uji Penyimpanan File Lokal Offline (`arsip_file_lokal`):**
   - Dari **Detail Penugasan** (bisa sebagai `Dispatcher` maupun `Driver`), tekan **Simpan Rekap ke Perangkat (`.txt` / `.csv`)** → pilih `.TXT` atau `.CSV` → tekan **Buka Arsip** pada snackbar (atau buka lewat tab **Arsip** / **Dashboard** / **Profil**).
   - Aktifkan **Mode Pesawat (Offline)** → buka layar **Arsip File Lokal**:
     - **Tab Rekap Laporan:** file `.txt`/`.csv` tetap muncul dan isinya dapat dibaca langsung secara offline.
     - **Tab Galeri Struk Lokal:** foto struk yang tersimpan di `filesDir/struk/` tetap tampil penuh secara offline.
