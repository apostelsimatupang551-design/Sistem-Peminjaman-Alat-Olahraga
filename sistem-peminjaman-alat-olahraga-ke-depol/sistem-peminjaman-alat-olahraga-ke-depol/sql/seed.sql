-- Data awal: 1 akun Depol (Single Approver), data Mahasiswa & AlatOlahraga IT Del

INSERT INTO depol (id_depol, nama_petugas, jabatan, kontak_depol) VALUES
    ('DEPOL-01', 'Budi Santoso', 'Ketua Depol IT Del', '081260001122');

INSERT INTO mahasiswa (nim, nama, prodi, no_telepon) VALUES
    ('41425010', 'Apostel Mangara Simatupang', 'D3 Teknologi Informasi', '081234560001'),
    ('41425047', 'Josua Renanta Sitorus', 'D3 Teknologi Informasi', '081234560002'),
    ('41425025', 'Debora Angelika Saragi', 'D3 Teknologi Informasi', '081234560003');

INSERT INTO alat_olahraga (kode_alat, nama_alat, kategori, stok_tersedia) VALUES
    ('ALT-01', 'Bola Futsal Molten', 'Futsal', 6),
    ('ALT-02', 'Raket Badminton Yonex', 'Badminton', 8),
    ('ALT-03', 'Net Voli Standar', 'Voli', 3),
    ('ALT-04', 'Bola Basket Spalding', 'Basket', 5),
    ('ALT-05', 'Shuttlecock Tabung', 'Badminton', 10);
