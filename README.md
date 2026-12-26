# FleetTrack — Aplikasi Android Logistik & Manajemen Armada

Final Project Mata Kuliah **Pengembangan Aplikasi Mobile (PAM) 2026**  
Penyusun: **Al-Bukhari Insan Kamil** — Universitas Muhammadiyah Yogyakarta  
Repository Android: `0270_FleetTrack`  
Repository Backend API (Terpisah): `0270_API_FleetTrack` *(Node.js + Express.js + Sequelize ORM + PostgreSQL Supabase + Vercel)*

FleetTrack adalah aplikasi Android native berbasis **Kotlin & Jetpack Compose (Material 3)** dengan arsitektur **MVVM** untuk membantu operasional perusahaan ekspedisi skala kecil (5–15 unit truk). Aplikasi ini mendukung **Role-Based UI** (`dispatcher` dan `driver`) serta berkomunikasi langsung dengan REST API terpisah tanpa menggunakan Room Database.

---

## 1. Arsitektur & Teknologi

| Komponen | Teknologi |
| --- | --- |
| Aplikasi Mobile | Kotlin, Jetpack Compose (Material 3), Navigation Compose (1 `NavHost`: Auth Graph & Main Graph) |
| Arsitektur | MVVM (`ViewModel` + `StateFlow` + `UiState`: `Idle`, `Loading`, `Success`, `Error`) |
| Networking | Retrofit2 + Converter Gson + OkHttp (`AuthInterceptor` JWT & `TokenAuthenticator` Auto-Refresh `401`) |
| Penyimpanan Sesi | Preferences DataStore (`access_token`, `refresh_token`, `role`, `user_name`, `user_email`) |
| Media & Penyimpanan Lokal | Coil Compose, internal storage `filesDir/struk/` & ekspor rekap `.txt`/`.csv` *(tanpa Room Database)* |
| Backend API (Repo Terpisah) | `0270_API_FleetTrack` — Express.js, PostgreSQL (Supabase), Sequelize ORM, JWT, Supabase Storage, Swagger `/api-docs`, format respons `{ status, message, data }` |

> **Konfigurasi Gradle saat ini:** AGP `9.4.1`, Kotlin `2.2.10`, Compose BOM `2026.02.01`, `minSdk = 24`, `targetSdk = 37`, `compileSdk = 37`, Java `11`.

---

## 2. Peran Pengguna & Navigasi (Sesuai SRS v0.5)

- **`dispatcher` (Admin Logistik):** Akses penuh CRUDS armada kendaraan, order pengiriman, penugasan armada, jadwal servis, verifikasi biaya operasional, dashboard rekap keseluruhan, serta ekspor/unduh laporan lokal.
- **`driver` (Supir):** Melihat unit & order yang ditugaskan, memperbarui status pengiriman dan status jalan penugasan, mencatat biaya operasional (BBM, tol, parkir/retribusi, lainnya) beserta upload foto struk, serta melihat arsip file lokal.
- **11 Rute Utama dalam 1 `NavHost`:**
  - **Auth Graph:** `splash`, `login`, `register`
  - **Main Graph:** `dashboard`, `armada_list` (`armada_form/{id?}`, `armada_detail/{id}`), `pengiriman_list` (`pengiriman_form/{id?}`, `pengiriman_detail/{id}`), `penugasan_list` (`penugasan_form/{id?}`, `penugasan_detail/{id}`), `biaya_list/{penugasanId?}` (`biaya_form/{id?}`, `biaya_detail/{id}`), `servis_list` (`servis_form/{id?}`), `arsip_file_lokal`, `profile`.

---

## 3. Checklist 8 Fitur SRS FleetTrack

| No | Fitur Utama | Kode SRS | Prioritas | Jenis | Status Mobile |
| --- | --- | --- | --- | --- | --- |
| 1 | Autentikasi & Manajemen Sesi (Register, Login, JWT Auto-Refresh 401, Logout, Splash, Profile) | `REQ-AUTH-1..8` | High | Auth & Session | [ ] Fondasi siap (TokenManager, Interceptor, Authenticator, NavHost) |
| 2 | Dashboard Ringkasan (Adaptif per Role & Bottom Navigation) | `REQ-DSH-1..3` | Medium | Dashboard | [ ] Belum dimulai |
| 3 | Manajemen Armada Kendaraan (`kendaraan`) | `REQ-ARM-1..5` | High | CRUDS | [ ] Belum dimulai |
| 4 | Manajemen Order Pengiriman (`pengiriman`) | `REQ-PGR-1..6` | High | CRUDS | [ ] Belum dimulai |
| 5 | Manajemen Penugasan Armada (`penugasan_armada`) | `REQ-TGS-1..5` | High | CRUDS | [ ] Belum dimulai |
| 6 | Pencatatan Biaya Operasional — BBM & Tol + Foto Struk (`log_biaya_operasional`) | `REQ-BYA-1..6` | High | CRUDS + Multipart | [ ] Belum dimulai |
| 7 | Jadwal Servis Berkala (`jadwal_servis`) | `REQ-SRV-1..5` | Medium | CRUDS | [ ] Belum dimulai |
| 8 | Penyimpanan File Lokal (`filesDir/struk/` & Ekspor `.txt`/`.csv`) | `REQ-FIL-1..4` | High | Local Storage | [ ] Belum dimulai |

---

## 4. Progress Mingguan (Weekly Progress)

> Linimasa progres di bawah ini direkonstruksi secara riil dari riwayat `git commit` pada repositori `0270_FleetTrack` (Pertemuan 9–16).

### 🗓️ Minggu 1 / Pertemuan 9 (22–25 Desember 2026)
- **Inisialisasi Proyek Android Jetpack Compose** (`12a7007`): setup awal proyek Android Compose (Material 3), Gradle Kotlin DSL, `libs.versions.toml`, dan konfigurasi `.gitignore`.
- **Dokumentasi Awal Proyek** (`9390f71`): menyusun `README.md` awal berisi gambaran proyek, rancangan database, dan checklist fitur SRS.
- **Fondasi Arsitektur MVVM, Networking JWT & Navigasi** *(dalam review / siap commit)*: penyelarasan pemisahan 2 repo (`0270_FleetTrack` & `0270_API_FleetTrack`), penambahan permission `INTERNET`, dependency Navigation Compose, ViewModel Compose, Retrofit2/Gson, OkHttp, Preferences DataStore, dan Coil Compose, implementasi `UiState`, `TokenManager`, `ApiResponse`, `AuthInterceptor`, `TokenAuthenticator` (auto-refresh `401`), `RetrofitClient`, serta `FleetTrackNavHost` (Auth Graph & Main Graph — 11 rute utama + rute turunan).

### 🗓️ Minggu 2 / Pertemuan 10 (Terjadwal)
- Implementasi layar & ViewModel Autentikasi (`splash`, `login`, `register`, `profile` + Logout) terhubung ke `/api/auth`.

### 🗓️ Minggu 3 / Pertemuan 11 (Terjadwal)
- Implementasi Dashboard Ringkasan adaptif per role (`dispatcher`/`driver`) beserta Bottom Navigation dan modul CRUDS Armada Kendaraan (`armada_list`, `armada_form`, `armada_detail`).

### 🗓️ Minggu 4 / Pertemuan 12 (Terjadwal)
- Implementasi modul CRUDS Order Pengiriman (`pengiriman_list`, `pengiriman_form`, `pengiriman_detail`) termasuk update status oleh Driver.

### 🗓️ Minggu 5 / Pertemuan 13 (Terjadwal)
- Implementasi modul CRUDS Penugasan Armada (`penugasan_list`, `penugasan_form`, `penugasan_detail`) dan alur mulai/selesai jalan Driver.

### 🗓️ Minggu 6 / Pertemuan 14 (Terjadwal)
- Implementasi Pencatatan Biaya Operasional (`biaya_list`, `biaya_form`, `biaya_detail`) dengan upload multipart foto struk, pratinjau Coil, selisih uang jalan, dan verifikasi Dispatcher.

### 🗓️ Minggu 7 / Pertemuan 15 (Terjadwal)
- Implementasi Jadwal Servis Berkala (`servis_list`, `servis_form`) dan Penyimpanan File Lokal (`filesDir/struk/`, ekspor `.txt`/`.csv`, layar `arsip_file_lokal`).

### 🗓️ Minggu 8 / Pertemuan 16 (Terjadwal)
- Integrasi end-to-end dengan backend Vercel, pengujian skenario dua peran (`dispatcher` & `driver`), uji kedaluwarsa token `401` auto-refresh, perbaikan bug, dan finalisasi presentasi.
