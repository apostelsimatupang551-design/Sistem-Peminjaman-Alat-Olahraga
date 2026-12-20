# Pernyataan Penggunaan AI & Human Agency Log (Minggu 15)

## Identitas Proyek
- **Judul Proyek:** Sistem Peminjaman Alat Olahraga ke Depol
- **Mata Kuliah:** Pemrograman Berorientasi Objek — Fakultas Vokasi, Institut Teknologi Del
- **Anggota Kelompok:**
  - Apostel Mangara Simatupang (41425010)
  - Josua Renanta Sitorus (41425047)
  - Debora Angelika Saragi (41425025)

## Deklarasi Penggunaan AI
Kami menyatakan bahwa alat bantu AI digunakan secara terbatas sebagai asisten pemrograman untuk membantu penyusunan kerangka awal kode, penulisan dokumentasi, dan perancangan kasus uji. Seluruh desain arsitektur (MVC + DAO), aturan bisnis (Single Approver Depol), verifikasi kode, dan pengujian dijalankan serta ditinjau sepenuhnya oleh anggota kelompok.

## Human Agency Log

| Tanggal | Aktivitas | Kontribusi AI | Keputusan & Verifikasi Manusia (Human Agency) |
| :--- | :--- | :--- | :--- |
| 2026-12-18 | Perancangan struktur Maven, DDL PostgreSQL, dan entitas domain | Menyusun kerangka `pom.xml`, `schema.sql`, `seed.sql`, dan kelas model | Tim memeriksa kesesuaian nama tabel, kolom, PK/FK, dan tipe data dengan ERD pada laporan progres |
| 2026-12-18 | Implementasi `PeminjamanService` dan lapisan DAO (`jdbc` & `memori`) | Membantu menulis implementasi DAO dan transaksi JDBC `PreparedStatement` | Tim memverifikasi isolasi `java.sql`, batas aturan bisnis (maks 3 unit, maks 7 hari), dan validasi Single Approver via `DepolDao.find()` |
| 2026-12-18 | Implementasi View, Controller, dan Pengujian JUnit 5 | Membantu menyusun `PeminjamanConsoleView`, `PeminjamanController`, dan skenario test | Tim menjalankan `mvn test`, memeriksa hasil tes hijau, dan memvalidasi alur interaksi konsol |
