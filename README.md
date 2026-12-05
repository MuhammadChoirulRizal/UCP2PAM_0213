# UCP2PAM_0213 — TernakKU

Aplikasi Mobile Manajemen Peternakan **TernakKU** berbasis Kotlin (Jetpack Compose, MVVM, Navigation Compose) yang terintegrasi dengan RESTful API Node.js/Express + MySQL dengan autentikasi dan otorisasi **JSON Web Token (JWT)**.

## Struktur Branch Repository
- `main`: Source code Aplikasi Mobile Kotlin (`TernakKU`).
- `backend`: Source code RESTful Backend API (`ternak-be` — Node.js/Express + Sequelize + MySQL).

## Fitur Utama Aplikasi Mobile
1. **Authentication & Authorization (JWT)**:
   - Register akun (`POST /api/v1/auth/register`) dengan validasi input sesuai backend.
   - Login (`POST /api/v1/auth/login`) dan penyimpanan token JWT melalui `SessionManager`.
   - `AuthInterceptor` OkHttp otomatis menyisipkan `Authorization: Bearer <token>` pada setiap request `/api/v1/hewan` dan menangani token expired/invalid (`401`/`403`).
   - Pengaturan Base URL server API langsung dari halaman Login (default `http://10.0.2.2:3000/api/v1/` untuk Emulator Android).
2. **Manajemen Ternak CRUDS (`/api/v1/hewan`)**:
   - **Create**: Tambah data hewan ternak lengkap dengan pilihan preset jenis, `DatePickerDialog` tanggal lahir (`YYYY-MM-DD`), preview format Rupiah, dan status (`tersedia`/`terjual`).
   - **Read**: Daftar katalog hewan, ringkasan statistik jumlah & nilai aset ternak tersedia, serta halaman detail hewan dengan estimasi umur.
   - **Update**: Ubah informasi hewan ternak maupun status ketersediaan.
   - **Delete**: Hapus data ternak dengan dialog konfirmasi.
   - **Search & Filter**: Pencarian real-time berdasarkan nama/jenis hewan dan filter status (`Semua`, `Tersedia`, `Terjual`).

## Tangkapan Layar
| Login | Katalog |
|:---:|:---:|
| <img src="docs/screenshots/00-login.png" width="320" /> | <img src="docs/screenshots/01-home.png" width="320" /> |

| Detail Hewan | Form Tambah/Edit |
|:---:|:---:|
| <img src="docs/screenshots/02-detail.png" width="320" /> | <img src="docs/screenshots/03-form.png" width="320" /> |

## Cara Menjalankan
1. Jalankan MySQL (XAMPP) dan pastikan database `ternak` sudah dibuat.
2. Pada branch `backend` (atau worktree `UCP2PAM_0213_backend`), jalankan `npm install` lalu `node src/index.js`.
3. Buka folder `UCP2PAM_0213` (branch `main`) di Android Studio dan jalankan aplikasi pada Emulator Android (API 24+) atau perangkat fisik (ubah Server URL ke IP laptop).
4. Pada Android 17 (API 37), izinkan akses **jaringan lokal / perangkat di sekitar** saat diminta agar aplikasi dapat menghubungi `10.0.2.2` atau IP laptop.

## Catatan Android 17 (API 37)
Mulai Android 17, akses ke alamat jaringan lokal (mis. `10.0.2.2` untuk emulator
atau `192.168.x.x` untuk HP fisik) memerlukan izin runtime
`ACCESS_LOCAL_NETWORK`. Aplikasi meminta izin tersebut saat pertama dibuka.
Jika pernah ditolak, buka **Pengaturan > Aplikasi > TernakKU > Izin > Perangkat
di sekitar** lalu aktifkan, atau gunakan tombol **Pengaturan** pada banner di
halaman login.

## Build APK
```bash
./gradlew assembleDebug
```
APK dihasilkan di `app/build/outputs/apk/debug/app-debug.apk`. Pada Windows,
set `JAVA_HOME` ke JDK 21 terlebih dahulu.

## Akun Demo
- Email: `demo0213@example.com`
- Password: `12345678`

Akun juga dapat dibuat dari halaman Register; aplikasi otomatis login setelah
pendaftaran berhasil.

## Dokumentasi
- `docs/AI_Prompt_Log_TernakKU.docx` — log penggunaan AI (diserahkan melalui MyKlass).
- Branch `backend` memuat daftar endpoint, model Sequelize, aturan validasi, dan
  dukungan query `?search=` serta `?status=`.
