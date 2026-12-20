# Sistem Peminjaman Alat Olahraga ke Depol (Institut Teknologi Del)

Aplikasi konsol Java berbasis Maven untuk mengelola peminjaman perlengkapan olahraga mahasiswa kepada **Depol (Departemen Olahraga)** di Institut Teknologi Del menggunakan arsitektur **MVC + pola DAO (JDBC PostgreSQL & Memori)** serta pengujian unit **JUnit 5**.

## Prasyarat
- Java Development Kit (JDK) 17 atau lebih baru
- Apache Maven 3.8+
- PostgreSQL 14+ (opsional jika menjalankan mode **Memori**, wajib untuk mode **JDBC**)

## Cara Setup Database PostgreSQL
1. Buat database baru di PostgreSQL:
   ```sql
   CREATE DATABASE peminjaman_depol;
   ```
2. Jalankan skrip DDL untuk membuat tabel (`mahasiswa`, `alat_olahraga`, `depol`, `peminjaman`):
   ```bash
   psql -U postgres -d peminjaman_depol -f sql/schema.sql
   ```
3. Jalankan skrip data awal:
   ```bash
   psql -U postgres -d peminjaman_depol -f sql/seed.sql
   ```
4. Sesuaikan kredensial pada `src/main/resources/db.properties`:
   ```properties
   db.url=jdbc:postgresql://localhost:5432/peminjaman_depol
   db.user=postgres
   db.password=postgres
   db.driver=org.postgresql.Driver
   ```

## Cara Menjalankan Pengujian & Aplikasi
1. Jalankan unit test JUnit 5:
   ```bash
   mvn test
   ```
2. Kompilasi aplikasi:
   ```bash
   mvn compile
   ```
3. Jalankan aplikasi konsol (pastikan dependensi PostgreSQL tersedia di classpath atau gunakan `mvn exec:java`):
   ```bash
   mvn dependency:copy-dependencies -DoutputDirectory=target/lib
   java -cp "target/classes;target/lib/*" id.ac.del.peminjamandepol.Main
   ```
   Saat aplikasi berjalan, pilih mode penyimpanan:
   - `1` = Mode Memori (tanpa database, langsung berisi data awal IT Del)
   - `2` = Mode JDBC PostgreSQL (membaca `db.properties`)

## Alur Peminjaman & Hak Akses Depol
1. **Mahasiswa** melihat daftar alat (`lihatAlat`), mengajukan peminjaman (`ajukanPinjam` — status awal `DIAJUKAN`, stok belum berkurang), atau menyerahkan pengembalian alat (`kembalikanAlat` dengan verifikasi Depol).
2. **Depol (Single Approver)** adalah satu-satunya pihak yang sah menyetujui atau menolak pengajuan (`approvePinjam` -> `DISETUJUI`, stok berkurang; `tolakPinjam` -> `DITOLAK`, stok tetap) serta memverifikasi pengembalian (`verifikasiKembali` -> `DIKEMBALIKAN`, stok bertambah kembali).
3. Untuk masuk ke menu Depol pada konsol, petugas harus memasukkan **ID Depol** yang terdaftar (default pada data awal: `DEPOL-01`) dan **PIN Akses Depol** (default: `123456`). ID Depol selalu divalidasi terhadap `DepolDao.find()`; pihak di luar Depol yang mencoba melakukan persetujuan/penolakan akan memicu `AksesApprovalException`.
