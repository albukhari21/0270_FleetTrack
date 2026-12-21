# FleetTrack — Sistem Logistik & Manajemen Armada Pengiriman Barang

Final Project Mata Kuliah **Pengembangan Aplikasi Mobile (PAM) 2026**  
Penyusun: **Al-Bukhari Insan Kamil** — Universitas Muhammadiyah Yogyakarta  
Repository: `0270_FleetTrack`

FleetTrack adalah aplikasi mobile berbasis **Android Jetpack Compose** dengan arsitektur **MVVM** yang terhubung ke REST API (**Node.js + Express.js**) dan database **MySQL** untuk membantu operasional ekspedisi skala kecil (5–15 unit truk).

---

## Teknologi yang Digunakan

| Komponen | Teknologi |
| --- | --- |
| Aplikasi Mobile | Kotlin, Jetpack Compose (Material 3), Navigation Compose |
| Arsitektur | MVVM (`ViewModel` + `StateFlow` / `UiState`) |
| Networking | Retrofit2 + OkHttp (JWT Interceptor & Auto-Refresh Authenticator) |
| Penyimpanan Lokal | DataStore / EncryptedSharedPreferences (token), Internal Storage `filesDir` (foto struk & arsip ekspor) |
| Backend API | Node.js + Express.js (REST API JSON, format `{ status, message, data }`) |
| Database | MySQL *(tanpa Room Database)* |

> **Catatan versi template Android saat ini:** AGP `9.4.1`, Kotlin `2.2.10`, Compose BOM `2026.02.01`, `minSdk = 24`, `targetSdk = 37`, `compileSdk = 37`, Java `11`.

---

## Peran Pengguna (Role-Based UI & API)

- **`dispatcher` (Admin Logistik):** Akses penuh manajemen armada, order pengiriman, penugasan armada, jadwal servis, serta verifikasi biaya operasional.
- **`driver` (Supir):** Melihat penugasan & kendaraan miliknya, memperbarui status pengantaran/tugas, serta mencatat biaya operasional beserta foto struk.

---

## Struktur Proyek

```text
0270_FleetTrack/        # Root proyek Android Studio (fleetrack/)
├── app/                # Source code Android Jetpack Compose (Kotlin)
├── gradle/             # Gradle wrapper & libs.versions.toml
├── backend/            # (Rencana) REST API Node.js + Express.js
├── database/           # (Rencana) Skema SQL 6 tabel MySQL (schema.sql)
├── docs/               # (Rencana) Dokumen SRS FleetTrack
├── .gitignore
└── README.md
```

---

## Checklist & Status Fitur (Sesuai SRS)

| No | Fitur Utama | Kode Kebutuhan | Prioritas | Jenis | Status |
| --- | --- | --- | --- | --- | --- |
| 1 | Autentikasi dan Manajemen Sesi (Register, Login, JWT Auto-Refresh, Logout, Splash, Profile) | `REQ-AUTH-1` s.d. `8` | High | Auth & Session | [ ] Belum dimulai |
| 2 | Dashboard Ringkasan (Adaptif per Role & Bottom Navigation) | `REQ-DSH-1` s.d. `3` | Medium | Dashboard | [ ] Belum dimulai |
| 3 | Manajemen Armada Kendaraan | `REQ-ARM-1` s.d. `5` | High | CRUDS | [ ] Belum dimulai |
| 4 | Manajemen Order Pengiriman | `REQ-PGR-1` s.d. `6` | High | CRUDS | [ ] Belum dimulai |
| 5 | Manajemen Penugasan Armada | `REQ-TGS-1` s.d. `5` | High | CRUDS | [ ] Belum dimulai |
| 6 | Pencatatan Biaya Operasional (BBM, Tol, dll. + Upload Foto Struk) | `REQ-BYA-1` s.d. `6` | High | CRUDS | [ ] Belum dimulai |
| 7 | Jadwal Servis Berkala | `REQ-SRV-1` s.d. `5` | Medium | CRUDS | [ ] Belum dimulai |
| 8 | Penyimpanan File Lokal (Galeri Struk & Ekspor Manifes `.txt`/`.csv`) | `REQ-FIL-1` s.d. `4` | High | Local Storage | [ ] Belum dimulai |

---

## Rancangan Database (6 Tabel MySQL)

1. `users` — akun pengguna (`dispatcher` / `driver`) dan `refresh_token`
2. `kendaraan` — data armada truk (`plat_nomor` unik, kapasitas, status, odometer)
3. `pengiriman` — data order pengiriman (`nomor_resi` unik, rute, muatan, status)
4. `penugasan_armada` — relasi order, kendaraan, driver, uang jalan, status tugas
5. `log_biaya_operasional` — catatan biaya lapangan, foto struk, status verifikasi
6. `jadwal_servis` — jadwal dan estimasi biaya perawatan armada

---

## Ringkasan Endpoint REST API

- **Auth:** `POST /api/auth/register`, `POST /api/auth/login`, `POST /api/auth/refresh`, `POST /api/auth/logout`
- **Kendaraan:** `GET/POST/PUT/DELETE /api/kendaraan` (`/:id`, `?search=...`)
- **Pengiriman:** `GET/POST/PUT/DELETE /api/pengiriman` (`/:id`, `?search=...`)
- **Penugasan:** `GET/POST/PUT/DELETE /api/penugasan` (`/:id`, `?search=...`)
- **Biaya:** `GET/POST/PUT/DELETE /api/biaya` (`/:id`, `?search=...&penugasan_id=...`, multipart upload)
- **Servis:** `GET/POST/PUT/DELETE /api/servis` (`/:id`, `?search=...`)

---

## Progress Mingguan

### Minggu 1 (22 Desember 2026)
- [x] Inisialisasi repository GitHub `0270_FleetTrack` di folder proyek Android Studio (`fleetrack/`).
- [x] Menambahkan template awal proyek Android Jetpack Compose.
- [x] Menyusun `.gitignore` (Android, Gradle, Node.js, `.env`) dan `README.md` awal (overview, checklist fitur SRS, dan log progress).
- **Rencana berikutnya:**
  - Membuat `database/schema.sql` untuk 6 tabel MySQL sesuai ERD di SRS.
  - Setup `backend/` (Node.js + Express) untuk endpoint `/api/auth` dan `/api/kendaraan`.
  - Menambahkan dependency networking & navigasi pada proyek Android.
