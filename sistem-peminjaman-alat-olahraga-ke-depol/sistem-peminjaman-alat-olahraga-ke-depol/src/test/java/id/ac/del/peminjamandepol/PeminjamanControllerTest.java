package id.ac.del.peminjamandepol;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import id.ac.del.peminjamandepol.controller.PeminjamanController;
import id.ac.del.peminjamandepol.dao.memori.AlatOlahragaDaoMemori;
import id.ac.del.peminjamandepol.dao.memori.DepolDaoMemori;
import id.ac.del.peminjamandepol.dao.memori.MahasiswaDaoMemori;
import id.ac.del.peminjamandepol.dao.memori.PeminjamanDaoMemori;
import id.ac.del.peminjamandepol.model.AlatOlahraga;
import id.ac.del.peminjamandepol.model.Depol;
import id.ac.del.peminjamandepol.model.Mahasiswa;
import id.ac.del.peminjamandepol.model.Peminjaman;
import id.ac.del.peminjamandepol.model.PeminjamanService;
import id.ac.del.peminjamandepol.model.StatusPeminjaman;
import id.ac.del.peminjamandepol.support.PeminjamanViewPalsu;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PeminjamanControllerTest {

    private AlatOlahragaDaoMemori alatDao;
    private PeminjamanDaoMemori peminjamanDao;
    private PeminjamanService service;

    @BeforeEach
    void setUp() {
        MahasiswaDaoMemori mahasiswaDao = new MahasiswaDaoMemori(List.of(
                new Mahasiswa("41425010", "Apostel Mangara Simatupang", "D3 TI", "081234560001")
        ));
        alatDao = new AlatOlahragaDaoMemori(List.of(
                new AlatOlahraga("ALT-01", "Bola Futsal Molten", "Futsal", 5)
        ));
        DepolDaoMemori depolDao = new DepolDaoMemori(
                new Depol("DEPOL-01", "Budi Santoso", "Ketua Depol IT Del", "081260001122")
        );
        peminjamanDao = new PeminjamanDaoMemori(alatDao);
        service = new PeminjamanService(mahasiswaDao, alatDao, depolDao, peminjamanDao);
    }

    @Test
    void alurLengkapAjukanSetujuiDanVerifikasiKembaliBerjalanSukses() {
        AtomicInteger counter = new AtomicInteger(0);
        PeminjamanViewPalsu view = new PeminjamanViewPalsu(
                // Mahasiswa: lihat alat -> ajukan pinjam -> kembali ke menu utama
                "1", "41425010",
                "1",
                "2", "ALT-01", "2", "2026-12-18", "2026-12-20",
                "0",
                // Depol: login -> approve -> verifikasi kembali -> keluar
                "2", "DEPOL-01", "123456",
                "2", "PMJ-001",
                "4", "PMJ-001",
                "0",
                "0"
        );

        PeminjamanController controller = new PeminjamanController(
                service, view, "123456", () -> String.format("PMJ-%03d", counter.incrementAndGet()));
        controller.jalankan();

        Peminjaman transaksiAkhir = peminjamanDao.findById("PMJ-001").orElseThrow();
        assertEquals(StatusPeminjaman.DIKEMBALIKAN, transaksiAkhir.getStatus());
        assertEquals(5, alatDao.findByKode("ALT-01").orElseThrow().getStokTersedia());
        assertTrue(view.getDaftarError().isEmpty());
        assertEquals(3, view.getDetailPeminjamanDitampilkan().size());
    }

    @Test
    void inputJumlahDanTanggalTidakValidMenampilkanPesanErrorKeView() {
        PeminjamanViewPalsu view = new PeminjamanViewPalsu(
                "1", "41425010",
                "2", "ALT-01", "bukan-angka",
                "2", "ALT-01", "2", "18-12-2026",
                "0",
                "0"
        );

        PeminjamanController controller = new PeminjamanController(service, view);
        controller.jalankan();

        assertEquals(2, view.getDaftarError().size());
        assertTrue(view.getDaftarError().get(0).contains("bilangan bulat"));
        assertTrue(view.getDaftarError().get(1).contains("yyyy-MM-dd"));
        assertTrue(peminjamanDao.findAll().isEmpty());
    }

    @Test
    void penolakanOlehDepolMengubahStatusMenjadiDitolakDanMenjagaStok() {
        AtomicInteger counter = new AtomicInteger(0);
        PeminjamanViewPalsu view = new PeminjamanViewPalsu(
                "1", "41425010", "2", "ALT-01", "2", "2026-12-18", "2026-12-19", "0",
                "2", "DEPOL-01", "123456", "3", "PMJ-001", "0",
                "0"
        );

        PeminjamanController controller = new PeminjamanController(
                service, view, "123456", () -> String.format("PMJ-%03d", counter.incrementAndGet()));
        controller.jalankan();

        assertEquals(StatusPeminjaman.DITOLAK, peminjamanDao.findById("PMJ-001").orElseThrow().getStatus());
        assertEquals(5, alatDao.findByKode("ALT-01").orElseThrow().getStokTersedia());
        assertTrue(view.getDaftarError().isEmpty());
    }

    @Test
    void loginDepolSalahDanVerifikasiPengembalianNonDepolMenampilkanError() {
        AtomicInteger counter = new AtomicInteger(0);
        PeminjamanViewPalsu view = new PeminjamanViewPalsu(
                // Ajukan dan approve dulu
                "1", "41425010", "2", "ALT-01", "1", "2026-12-18", "2026-12-19", "0",
                "2", "DEPOL-01", "999999", // PIN salah
                "2", "DEPOL-01", "123456", "2", "PMJ-001", "0",
                // Mahasiswa mencoba kembalikan dengan ID Depol tidak sah
                "1", "41425010", "4", "PMJ-001", "PIHAK-LUAR", "0",
                "0"
        );

        PeminjamanController controller = new PeminjamanController(
                service, view, "123456", () -> String.format("PMJ-%03d", counter.incrementAndGet()));
        controller.jalankan();

        assertEquals(2, view.getDaftarError().size());
        assertTrue(view.getDaftarError().get(0).contains("Akses ditolak"));
        assertTrue(view.getDaftarError().get(1).contains("Akses ditolak"));
        assertEquals(StatusPeminjaman.DISETUJUI, peminjamanDao.findById("PMJ-001").orElseThrow().getStatus());
    }
}
