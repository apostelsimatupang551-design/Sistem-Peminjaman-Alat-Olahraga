# Spesifikasi Proyek (Ringkasan Satu Halaman)

| Komponen | Keterangan |
| :--- | :--- |
| **Nama Aplikasi** | Sistem Peminjaman Alat Olahraga ke Depol |
| **Kalimat Tujuan** | Mengelola pengajuan peminjaman, persetujuan tunggal (single approval) oleh Depol, dan pengembalian perlengkapan olahraga bagi mahasiswa Institut Teknologi Del. |
| **Pengguna & Perintah** | **Mahasiswa**: `lihatAlat`, `ajukanPinjam`, `kembalikanAlat`<br>**Depol (Single Approver)**: `lihatPengajuan`, `approvePinjam`, `tolakPinjam`, `verifikasiKembali` |
| **Entitas Data & Tabel** | **Mahasiswa** (`mahasiswa`): `nim`, `nama`, `prodi`, `no_telepon`<br>**AlatOlahraga** (`alat_olahraga`): `kode_alat`, `nama_alat`, `kategori`, `stok_tersedia`<br>**Depol** (`depol`): `id_depol`, `nama_petugas`, `jabatan`, `kontak_depol`<br>**Peminjaman** (`peminjaman`): `id_peminjaman`, `tanggal_pinjam`, `tanggal_kembali`, `status` (+ `nim`, `kode_alat`, `id_depol`, `jumlah`) |
| **Aturan Bisnis Utama** | 1. Jumlah alat yang dipinjam harus `> 0`, maksimal 3 unit per transaksi, maksimal durasi 7 hari, dan stok tersedia mencukupi.<br>2. Satu-satunya entitas yang berhak melakukan persetujuan (approval) atau penolakan adalah Depol (diperiksa via `DepolDao.find()`).<br>3. Status transaksi dikelola terstandar menggunakan enum `StatusPeminjaman` (`DIAJUKAN`, `DISETUJUI`, `DITOLAK`, `DIKEMBALIKAN`).<br>4. Setiap method transaksi utama di `PeminjamanService` wajib melibatkan keempat entitas (`Mahasiswa`, `AlatOlahraga`, `Depol`, `Peminjaman`).<br>5. Stok berkurang hanya saat `approvePeminjaman` berhasil dan bertambah kembali saat `kembalikanAlat` diverifikasi Depol. |
| **Tampilan & Teknologi** | Konsol Interaktif berbasis Java 17 (Maven, PostgreSQL JDBC Driver, Arsitektur MVC + DAO JDBC/Memori, JUnit 5). |
| **Peran Anggota** | Model & Aturan Bisnis; Data (DAO, SQL & Koneksi); View (Antarmuka); Controller, Exception & Main. |
