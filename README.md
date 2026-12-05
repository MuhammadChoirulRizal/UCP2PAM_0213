# TernakKU RESTful Backend (`backend` branch)

Backend API berbasis Node.js, Express, Sequelize, dan MySQL untuk ekosistem manajemen peternakan **TernakKU**.

## Menjalankan Backend
1. Pastikan MySQL aktif (XAMPP/MySQL Server) dan database `ternak` sudah tersedia (`CREATE DATABASE IF NOT EXISTS ternak;`).
2. Sesuaikan file `.env` bila perlu (`DB_NAME`, `DB_USER`, `DB_PASSWORD`, `DB_HOST`, `DB_PORT`, `PORT`, `JWT_SECRET`).
3. Install dependencies dan jalankan server:
   ```bash
   npm install
   npm start
   ```

## Model Sequelize (Struktur Database)
1. **Tabel `Accounts`** (`src/models/Account.model.js`)
   - `id`: `UUID` (Primary Key, default `UUIDV4`)
   - `username`: `STRING` (Unique, Not Null)
   - `email`: `STRING` (Unique, Not Null)
   - `password`: `STRING` (Hashed with `bcrypt`, Not Null)
2. **Tabel `Hewans`** (`src/models/Hewan.model.js`)
   - `id`: `INTEGER` (Auto Increment, Primary Key)
   - `nama`: `STRING` (Not Null)
   - `jenis`: `STRING` (Not Null)
   - `tanggal_lahir`: `DATEONLY` (Nullable, format `YYYY-MM-DD`)
   - `harga`: `INTEGER` (Not Null)
   - `status`: `ENUM('tersedia', 'terjual')` (Default `'tersedia'`)

## Endpoint API (`/api/v1`)
- `GET /health` — Cek status server & koneksi MySQL.
- `POST /api/v1/auth/register` — Registrasi akun baru.
- `POST /api/v1/auth/login` — Login & mendapatkan JWT token (`expiresIn: 1d`).
- `GET /api/v1/hewan` — Ambil semua data hewan (JWT Protected).
  - Mendukung query pencarian: `?search=sapi` (mencari pada `nama` dan `jenis`).
  - Mendukung filter status: `?status=tersedia` atau `?status=terjual`.
  - Contoh gabungan: `GET /api/v1/hewan?search=sapi&status=tersedia`.
- `GET /api/v1/hewan/:id` — Ambil detail hewan berdasarkan ID (JWT Protected).
- `POST /api/v1/hewan` — Tambah hewan baru (JWT Protected).
- `PUT /api/v1/hewan/:id` — Perbarui data hewan (JWT Protected).
- `DELETE /api/v1/hewan/:id` — Hapus data hewan (JWT Protected).

## Validasi Payload Hewan
Payload `POST` dan `PUT` divalidasi dengan `express-validator` sebelum masuk ke
service. Bila tidak valid, server merespons `400` dengan daftar `errors`.

- `nama` dan `jenis` wajib diisi (tidak boleh kosong).
- `harga` wajib berupa angka lebih dari 0.
- `tanggal_lahir` berformat `YYYY-MM-DD` dan tidak boleh di masa depan.
- `status` hanya boleh `tersedia` atau `terjual` (opsional, default `tersedia`).

## Akun Demo
- Email: `demo0213@example.com`
- Password: `12345678`
