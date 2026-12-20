# Pembagian Tugas Anggota Kelompok per Paket

**Kelompok Proyek — Pemrograman Berorientasi Objek (Institut Teknologi Del, 2026)**
1. Apostel Mangara Simatupang (41425010)
2. Josua Renanta Sitorus (41425047)
3. Debora Angelika Saragi (41425025)

| Peran | Paket & Berkas yang Dikerjakan | Target Verifikasi (Hasil Diperiksa) | Penanggung Jawab |
| :--- | :--- | :--- | :--- |
| **Model dan Aturan Bisnis** | `model/` (`Mahasiswa`, `AlatOlahraga`, `Depol`, `Peminjaman`, `StatusPeminjaman`, `PeminjamanService`) & kontrak interface `dao/` | Lulus JUnit 5 `PeminjamanServiceTest` menggunakan implementasi `dao/memori/` | Apostel Mangara Simatupang (41425010) |
| **Data (DAO, SQL & Koneksi)** | `sql/` (`schema.sql`, `seed.sql`), `resources/db.properties`, `util/KoneksiDatabase.java`, `dao/jdbc/`, dan `dao/memori/` | Lulus uji integrasi kelas `*DaoJdbc` dengan database PostgreSQL dan isolasi `java.sql` | Josua Renanta Sitorus (41425047) |
| **View (Antarmuka)** | `view/` (`PeminjamanView.java` dan `PeminjamanConsoleView.java`) | Tampilan konsol interaktif menampilkan daftar alat, pengajuan, dan pesan dari Controller | Debora Angelika Saragi (41425025) |
| **Controller, Exception & Main** | `controller/PeminjamanController.java`, `exception/*`, `Main.java`, serta `test/support/PeminjamanViewPalsu.java` | Lulus JUnit 5 `PeminjamanControllerTest` menggunakan `PeminjamanViewPalsu` | Kolaborasi Tim (Apostel, Josua, Debora) |
