-- Skema PostgreSQL: Sistem Peminjaman Alat Olahraga ke Depol (Institut Teknologi Del)

DROP TABLE IF EXISTS peminjaman;
DROP TABLE IF EXISTS alat_olahraga;
DROP TABLE IF EXISTS mahasiswa;
DROP TABLE IF EXISTS depol;

CREATE TABLE mahasiswa (
    nim VARCHAR(15) PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    prodi VARCHAR(50) NOT NULL,
    no_telepon VARCHAR(20) NOT NULL
);

CREATE TABLE alat_olahraga (
    kode_alat VARCHAR(15) PRIMARY KEY,
    nama_alat VARCHAR(100) NOT NULL,
    kategori VARCHAR(50) NOT NULL,
    stok_tersedia INT NOT NULL CHECK (stok_tersedia >= 0)
);

CREATE TABLE depol (
    id_depol VARCHAR(15) PRIMARY KEY,
    nama_petugas VARCHAR(100) NOT NULL,
    jabatan VARCHAR(50) NOT NULL,
    kontak_depol VARCHAR(20) NOT NULL
);

CREATE TABLE peminjaman (
    id_peminjaman VARCHAR(20) PRIMARY KEY,
    nim VARCHAR(15) NOT NULL REFERENCES mahasiswa(nim),
    kode_alat VARCHAR(15) NOT NULL REFERENCES alat_olahraga(kode_alat),
    id_depol VARCHAR(15) NOT NULL REFERENCES depol(id_depol),
    jumlah INT NOT NULL CHECK (jumlah > 0),
    tanggal_pinjam DATE NOT NULL,
    tanggal_kembali DATE NOT NULL,
    status VARCHAR(20) NOT NULL CHECK (status IN ('DIAJUKAN', 'DISETUJUI', 'DITOLAK', 'DIKEMBALIKAN'))
);
