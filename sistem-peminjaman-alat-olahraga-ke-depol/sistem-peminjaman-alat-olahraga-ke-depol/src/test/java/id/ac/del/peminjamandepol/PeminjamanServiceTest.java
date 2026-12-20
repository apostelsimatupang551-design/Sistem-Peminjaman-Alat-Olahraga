package id.ac.del.peminjamandepol;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import id.ac.del.peminjamandepol.dao.memori.AlatOlahragaDaoMemori;
import id.ac.del.peminjamandepol.dao.memori.DepolDaoMemori;
import id.ac.del.peminjamandepol.dao.memori.MahasiswaDaoMemori;
import id.ac.del.peminjamandepol.dao.memori.PeminjamanDaoMemori;
import id.ac.del.peminjamandepol.exception.AksesApprovalException;
import id.ac.del.peminjamandepol.exception.AturanBisnisException;
import id.ac.del.peminjamandepol.exception.DataTidakDitemukanException;
import id.ac.del.peminjamandepol.exception.StokAlatHabisException;
import id.ac.del.peminjamandepol.model.AlatOlahraga;
import id.ac.del.peminjamandepol.model.Depol;
import id.ac.del.peminjamandepol.model.Mahasiswa;
import id.ac.del.peminjamandepol.model.Peminjaman;
import id.ac.del.peminjamandepol.model.PeminjamanService;
import id.ac.del.peminjamandepol.model.StatusPeminjaman;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PeminjamanServiceTest {

    private MahasiswaDaoMemori mahasiswaDao;
    private AlatOlahragaDaoMemori alatDao;
    private DepolDaoMemori depolDao;
    private PeminjamanDaoMemori peminjamanDao;
    private PeminjamanService service;

    private Mahasiswa mahasiswa;
    private AlatOlahraga bolaFutsal;
    private Depol depolSah;

    @BeforeEach
    void setUp() {
        mahasiswa = new Mahasiswa("41425010", "Apostel Mangara Simatupang", "D3 TI", "081234560001");
        bolaFutsal = new AlatOlahraga("ALT-01", "Bola Futsal Molten", "Futsal", 3);
        depolSah = new Depol("DEPOL-01", "Budi Santoso", "Ketua Depol IT Del", "081260001122");

        mahasiswaDao = new MahasiswaDaoMemori(List.of(mahasiswa));
        alatDao = new AlatOlahragaDaoMemori(List.of(bolaFutsal));
        depolDao = new DepolDaoMemori(depolSah);
        peminjamanDao = new PeminjamanDaoMemori(alatDao);

        service = new PeminjamanService(mahasiswaDao, alatDao, depolDao, peminjamanDao);
    }

    @Test
    void ajukanPeminjamanValidMenghasilkanStatusDiajukanTanpaMengurangiStok() {
        Peminjaman transaksi = buatTransaksi("PMJ-001", 2, LocalDate.of(2026, 12, 18), LocalDate.of(2026, 12, 20));

        Peminjaman hasil = service.ajukanPeminjaman(mahasiswa, bolaFutsal, depolSah, transaksi);

        assertEquals(StatusPeminjaman.DIAJUKAN, hasil.getStatus());
        assertEquals(3, alatDao.findByKode("ALT-01").orElseThrow().getStokTersedia());
    }

    @Test
    void ajukanPeminjamanJumlahNolAtauNegatifMelemparAturanBisnisException() {
        Peminjaman jumlahNol = buatTransaksi("PMJ-002", 0, LocalDate.of(2026, 12, 18), LocalDate.of(2026, 12, 19));
        Peminjaman jumlahNegatif = buatTransaksi("PMJ-003", -1, LocalDate.of(2026, 12, 18), LocalDate.of(2026, 12, 19));

        assertThrows(AturanBisnisException.class,
                () -> service.ajukanPeminjaman(mahasiswa, bolaFutsal, depolSah, jumlahNol));
        assertThrows(AturanBisnisException.class,
                () -> service.ajukanPeminjaman(mahasiswa, bolaFutsal, depolSah, jumlahNegatif));
    }

    @Test
    void ajukanPeminjamanMelebihiBatasUnitAtauHariMelemparAturanBisnisException() {
        alatDao.save(new AlatOlahraga("ALT-02", "Shuttlecock", "Badminton", 10));
        AlatOlahraga shuttlecock = alatDao.findByKode("ALT-02").orElseThrow();

        Peminjaman lebihUnit = new Peminjaman(
                "PMJ-004", mahasiswa.getNim(), shuttlecock.getKodeAlat(), depolSah.getIdDepol(),
                4, LocalDate.of(2026, 12, 18), LocalDate.of(2026, 12, 19));
        Peminjaman lebihHari = buatTransaksi(
                "PMJ-005", 1, LocalDate.of(2026, 12, 18), LocalDate.of(2026, 12, 26));

        assertThrows(AturanBisnisException.class,
                () -> service.ajukanPeminjaman(mahasiswa, shuttlecock, depolSah, lebihUnit));
        assertThrows(AturanBisnisException.class,
                () -> service.ajukanPeminjaman(mahasiswa, bolaFutsal, depolSah, lebihHari));
    }

    @Test
    void ajukanPeminjamanStokTidakCukupMelemparStokAlatHabisException() {
        alatDao.updateStok("ALT-01", 1);
        AlatOlahraga alatTerkini = alatDao.findByKode("ALT-01").orElseThrow();
        Peminjaman transaksi = buatTransaksi("PMJ-006", 2, LocalDate.of(2026, 12, 18), LocalDate.of(2026, 12, 20));

        assertThrows(StokAlatHabisException.class,
                () -> service.ajukanPeminjaman(mahasiswa, alatTerkini, depolSah, transaksi));
    }

    @Test
    void ajukanPeminjamanMahasiswaTidakAdaMelemparDataTidakDitemukanException() {
        Mahasiswa bukanMahasiswa = new Mahasiswa("99999999", "Anonim", "TI", "0811");
        Peminjaman transaksi = new Peminjaman(
                "PMJ-007", "99999999", "ALT-01", "DEPOL-01",
                1, LocalDate.of(2026, 12, 18), LocalDate.of(2026, 12, 19));

        assertThrows(DataTidakDitemukanException.class,
                () -> service.ajukanPeminjaman(bukanMahasiswa, bolaFutsal, depolSah, transaksi));
    }

    @Test
    void approvePeminjamanOlehDepolSahMengubahStatusDanMengurangiStok() {
        Peminjaman transaksi = buatTransaksi("PMJ-008", 2, LocalDate.of(2026, 12, 18), LocalDate.of(2026, 12, 20));
        service.ajukanPeminjaman(mahasiswa, bolaFutsal, depolSah, transaksi);

        Peminjaman disetujui = service.approvePeminjaman(depolSah, transaksi, mahasiswa, bolaFutsal);

        assertEquals(StatusPeminjaman.DISETUJUI, disetujui.getStatus());
        assertEquals(1, alatDao.findByKode("ALT-01").orElseThrow().getStokTersedia());
    }

    @Test
    void approvePeminjamanOlehPihakSelainDepolMelemparAksesApprovalException() {
        Peminjaman transaksi = buatTransaksi("PMJ-009", 1, LocalDate.of(2026, 12, 18), LocalDate.of(2026, 12, 19));
        service.ajukanPeminjaman(mahasiswa, bolaFutsal, depolSah, transaksi);
        Depol penyusup = new Depol("BEM-01", "Pihak Lain", "Bukan Depol", "0800");

        assertThrows(AksesApprovalException.class,
                () -> service.approvePeminjaman(penyusup, transaksi, mahasiswa, bolaFutsal));
        assertEquals(StatusPeminjaman.DIAJUKAN,
                peminjamanDao.findById("PMJ-009").orElseThrow().getStatus());
    }

    @Test
    void approvePeminjamanGagalJikaStokSudahHabisSaatPersetujuan() {
        Peminjaman pengajuanPertama = buatTransaksi("PMJ-010", 2, LocalDate.of(2026, 12, 18), LocalDate.of(2026, 12, 20));
        Peminjaman pengajuanKedua = buatTransaksi("PMJ-011", 2, LocalDate.of(2026, 12, 18), LocalDate.of(2026, 12, 20));
        service.ajukanPeminjaman(mahasiswa, bolaFutsal, depolSah, pengajuanPertama);
        service.ajukanPeminjaman(mahasiswa, bolaFutsal, depolSah, pengajuanKedua);

        service.approvePeminjaman(depolSah, pengajuanPertama, mahasiswa, bolaFutsal);

        assertThrows(StokAlatHabisException.class,
                () -> service.approvePeminjaman(depolSah, pengajuanKedua, mahasiswa, bolaFutsal));
        assertEquals(1, alatDao.findByKode("ALT-01").orElseThrow().getStokTersedia());
    }

    @Test
    void tolakPeminjamanOlehDepolMengubahStatusMenjadiDitolakTanpaMengurangiStok() {
        Peminjaman transaksi = buatTransaksi("PMJ-012", 2, LocalDate.of(2026, 12, 18), LocalDate.of(2026, 12, 20));
        service.ajukanPeminjaman(mahasiswa, bolaFutsal, depolSah, transaksi);

        Peminjaman ditolak = service.tolakPeminjaman(depolSah, transaksi, mahasiswa, bolaFutsal);

        assertEquals(StatusPeminjaman.DITOLAK, ditolak.getStatus());
        assertEquals(3, alatDao.findByKode("ALT-01").orElseThrow().getStokTersedia());
    }

    @Test
    void tolakPeminjamanOlehNonDepolMelemparAksesApprovalException() {
        Peminjaman transaksi = buatTransaksi("PMJ-013", 1, LocalDate.of(2026, 12, 18), LocalDate.of(2026, 12, 19));
        service.ajukanPeminjaman(mahasiswa, bolaFutsal, depolSah, transaksi);
        Depol nonDepol = new Depol("DOSEN-01", "Pihak Non Depol", "Dosen", "0800");

        assertThrows(AksesApprovalException.class,
                () -> service.tolakPeminjaman(nonDepol, transaksi, mahasiswa, bolaFutsal));
    }

    @Test
    void kembalikanAlatTerverifikasiDepolMengembalikanStatusDanStok() {
        Peminjaman transaksi = buatTransaksi("PMJ-014", 2, LocalDate.of(2026, 12, 18), LocalDate.of(2026, 12, 20));
        service.ajukanPeminjaman(mahasiswa, bolaFutsal, depolSah, transaksi);
        service.approvePeminjaman(depolSah, transaksi, mahasiswa, bolaFutsal);
        assertEquals(1, alatDao.findByKode("ALT-01").orElseThrow().getStokTersedia());

        Peminjaman dikembalikan = service.kembalikanAlat(mahasiswa, bolaFutsal, depolSah, transaksi);

        assertEquals(StatusPeminjaman.DIKEMBALIKAN, dikembalikan.getStatus());
        assertEquals(3, alatDao.findByKode("ALT-01").orElseThrow().getStokTersedia());
    }

    @Test
    void kembalikanAlatYangBelumDisetujuiMelemparAturanBisnisException() {
        Peminjaman transaksi = buatTransaksi("PMJ-015", 1, LocalDate.of(2026, 12, 18), LocalDate.of(2026, 12, 19));
        service.ajukanPeminjaman(mahasiswa, bolaFutsal, depolSah, transaksi);

        assertThrows(AturanBisnisException.class,
                () -> service.kembalikanAlat(mahasiswa, bolaFutsal, depolSah, transaksi));
    }

    @Test
    void kembalikanAlatOlehNonDepolMelemparAksesApprovalException() {
        Peminjaman transaksi = buatTransaksi("PMJ-016", 1, LocalDate.of(2026, 12, 18), LocalDate.of(2026, 12, 19));
        service.ajukanPeminjaman(mahasiswa, bolaFutsal, depolSah, transaksi);
        service.approvePeminjaman(depolSah, transaksi, mahasiswa, bolaFutsal);

        Depol bukanDepol = new Depol("ORANG-LAIN", "Bukan Petugas", "Lainnya", "0800");
        assertThrows(AksesApprovalException.class,
                () -> service.kembalikanAlat(mahasiswa, bolaFutsal, bukanDepol, transaksi));
    }

    private Peminjaman buatTransaksi(
            String id,
            int jumlah,
            LocalDate tanggalPinjam,
            LocalDate tanggalKembali) {
        return new Peminjaman(
                id,
                mahasiswa.getNim(),
                bolaFutsal.getKodeAlat(),
                depolSah.getIdDepol(),
                jumlah,
                tanggalPinjam,
                tanggalKembali);
    }
}
