package id.ac.del.peminjamandepol.model;

import id.ac.del.peminjamandepol.dao.AlatOlahragaDao;
import id.ac.del.peminjamandepol.dao.DepolDao;
import id.ac.del.peminjamandepol.dao.MahasiswaDao;
import id.ac.del.peminjamandepol.dao.PeminjamanDao;
import id.ac.del.peminjamandepol.exception.AksesApprovalException;
import id.ac.del.peminjamandepol.exception.AturanBisnisException;
import id.ac.del.peminjamandepol.exception.DataTidakDitemukanException;
import id.ac.del.peminjamandepol.exception.StokAlatHabisException;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;

/**
 * Layanan domain yang mengatur seluruh aturan bisnis peminjaman alat olahraga ke Depol IT Del.
 * Setiap transaksi utama melibatkan keempat entitas: Mahasiswa, AlatOlahraga, Depol, dan Peminjaman.
 */
public class PeminjamanService {

    public static final int MAKS_JUMLAH_UNIT = 3;
    public static final long MAKS_DURASI_HARI = 7;

    private final MahasiswaDao mahasiswaDao;
    private final AlatOlahragaDao alatOlahragaDao;
    private final DepolDao depolDao;
    private final PeminjamanDao peminjamanDao;

    public PeminjamanService(
            MahasiswaDao mahasiswaDao,
            AlatOlahragaDao alatOlahragaDao,
            DepolDao depolDao,
            PeminjamanDao peminjamanDao) {
        this.mahasiswaDao = Objects.requireNonNull(mahasiswaDao, "mahasiswaDao wajib diisi");
        this.alatOlahragaDao = Objects.requireNonNull(alatOlahragaDao, "alatOlahragaDao wajib diisi");
        this.depolDao = Objects.requireNonNull(depolDao, "depolDao wajib diisi");
        this.peminjamanDao = Objects.requireNonNull(peminjamanDao, "peminjamanDao wajib diisi");
    }

    /**
     * Mengajukan permohonan peminjaman alat olahraga oleh mahasiswa kepada Depol.
     * Stok belum dikurangi sampai disetujui oleh Depol.
     */
    public Peminjaman ajukanPeminjaman(
            Mahasiswa mhs,
            AlatOlahraga alat,
            Depol depol,
            Peminjaman transaksi) {
        Mahasiswa mhsSah = validasiMahasiswa(mhs);
        AlatOlahraga alatTersedia = validasiAlat(alat);
        Depol depolSah = depolDao.find()
                .filter(d -> depol != null && d.getIdDepol().equals(depol.getIdDepol()))
                .orElseThrow(() -> new DataTidakDitemukanException("Depol tujuan tidak ditemukan."));

        validasiAturanPinjam(transaksi);
        validasiRelasiEntitas(transaksi, mhsSah, alatTersedia, depolSah);

        if (peminjamanDao.findById(transaksi.getIdPeminjaman()).isPresent()) {
            throw new AturanBisnisException(
                    "ID peminjaman " + transaksi.getIdPeminjaman() + " sudah terdaftar.");
        }

        validasiKetersediaanStok(alatTersedia, transaksi.getJumlah());

        Peminjaman pengajuan = new Peminjaman(
                transaksi.getIdPeminjaman(),
                mhsSah.getNim(),
                alatTersedia.getKodeAlat(),
                depolSah.getIdDepol(),
                transaksi.getJumlah(),
                transaksi.getTanggalPinjam(),
                transaksi.getTanggalKembali(),
                StatusPeminjaman.DIAJUKAN);
        peminjamanDao.save(pengajuan);
        transaksi.setStatus(StatusPeminjaman.DIAJUKAN);
        return pengajuan;
    }

    /**
     * Menyetujui pengajuan peminjaman oleh Depol (Single Approver) dan mengurangi stok alat.
     */
    public Peminjaman approvePeminjaman(
            Depol depol,
            Peminjaman transaksi,
            Mahasiswa mhs,
            AlatOlahraga alat) {
        Depol depolSah = verifikasiOtoritasDepol(depol);
        Mahasiswa mhsSah = validasiMahasiswa(mhs);
        AlatOlahraga alatTersedia = validasiAlat(alat);
        Peminjaman transaksiSah = validasiTransaksiAda(transaksi);

        validasiRelasiEntitas(transaksiSah, mhsSah, alatTersedia, depolSah);
        validasiStatusTransaksi(transaksiSah, StatusPeminjaman.DIAJUKAN, "disetujui");
        validasiKetersediaanStok(alatTersedia, transaksiSah.getJumlah());

        int stokBaru = alatTersedia.getStokTersedia() - transaksiSah.getJumlah();
        peminjamanDao.updateStatusDanStok(
                transaksiSah.getIdPeminjaman(),
                StatusPeminjaman.DISETUJUI,
                alatTersedia.getKodeAlat(),
                stokBaru);

        transaksiSah.setStatus(StatusPeminjaman.DISETUJUI);
        transaksi.setStatus(StatusPeminjaman.DISETUJUI);
        alat.setStokTersedia(stokBaru);
        return transaksiSah;
    }

    /**
     * Menolak pengajuan peminjaman oleh Depol (Single Approver) tanpa mengubah stok alat.
     */
    public Peminjaman tolakPeminjaman(
            Depol depol,
            Peminjaman transaksi,
            Mahasiswa mhs,
            AlatOlahraga alat) {
        Depol depolSah = verifikasiOtoritasDepol(depol);
        Mahasiswa mhsSah = validasiMahasiswa(mhs);
        AlatOlahraga alatTersedia = validasiAlat(alat);
        Peminjaman transaksiSah = validasiTransaksiAda(transaksi);

        validasiRelasiEntitas(transaksiSah, mhsSah, alatTersedia, depolSah);
        validasiStatusTransaksi(transaksiSah, StatusPeminjaman.DIAJUKAN, "ditolak");

        peminjamanDao.updateStatus(transaksiSah.getIdPeminjaman(), StatusPeminjaman.DITOLAK);
        transaksiSah.setStatus(StatusPeminjaman.DITOLAK);
        transaksi.setStatus(StatusPeminjaman.DITOLAK);
        return transaksiSah;
    }

    /**
     * Mencatat pengembalian alat oleh mahasiswa yang diverifikasi Depol dan mengembalikan stok.
     */
    public Peminjaman kembalikanAlat(
            Mahasiswa mhs,
            AlatOlahraga alat,
            Depol depol,
            Peminjaman transaksi) {
        Depol depolSah = verifikasiOtoritasDepol(depol);
        Mahasiswa mhsSah = validasiMahasiswa(mhs);
        AlatOlahraga alatTersedia = validasiAlat(alat);
        Peminjaman transaksiSah = validasiTransaksiAda(transaksi);

        validasiRelasiEntitas(transaksiSah, mhsSah, alatTersedia, depolSah);
        validasiStatusTransaksi(transaksiSah, StatusPeminjaman.DISETUJUI, "dikembalikan");

        int stokBaru = alatTersedia.getStokTersedia() + transaksiSah.getJumlah();
        peminjamanDao.updateStatusDanStok(
                transaksiSah.getIdPeminjaman(),
                StatusPeminjaman.DIKEMBALIKAN,
                alatTersedia.getKodeAlat(),
                stokBaru);

        transaksiSah.setStatus(StatusPeminjaman.DIKEMBALIKAN);
        transaksi.setStatus(StatusPeminjaman.DIKEMBALIKAN);
        alat.setStokTersedia(stokBaru);
        return transaksiSah;
    }

    public List<AlatOlahraga> daftarAlat() {
        return alatOlahragaDao.findAll();
    }

    public List<Peminjaman> daftarPeminjaman() {
        return peminjamanDao.findAll();
    }

    public List<Peminjaman> daftarPeminjamanByStatus(StatusPeminjaman status) {
        return peminjamanDao.findByStatus(status);
    }

    public List<Peminjaman> daftarPeminjamanByMahasiswa(String nim) {
        return peminjamanDao.findByNim(nim);
    }

    public Mahasiswa cariMahasiswa(String nim) {
        if (isBlank(nim)) {
            throw new DataTidakDitemukanException("NIM mahasiswa wajib diisi.");
        }
        return mahasiswaDao.findByNim(nim)
                .orElseThrow(() -> new DataTidakDitemukanException(
                        "Mahasiswa dengan NIM " + nim + " tidak ditemukan."));
    }

    public AlatOlahraga cariAlat(String kodeAlat) {
        if (isBlank(kodeAlat)) {
            throw new DataTidakDitemukanException("Kode alat wajib diisi.");
        }
        return alatOlahragaDao.findByKode(kodeAlat)
                .orElseThrow(() -> new DataTidakDitemukanException(
                        "Alat olahraga dengan kode " + kodeAlat + " tidak ditemukan."));
    }

    public Depol cariDepol() {
        return depolDao.find()
                .orElseThrow(() -> new DataTidakDitemukanException("Data Depol belum tersedia."));
    }

    public Peminjaman cariPeminjaman(String idPeminjaman) {
        if (isBlank(idPeminjaman)) {
            throw new DataTidakDitemukanException("ID peminjaman wajib diisi.");
        }
        return peminjamanDao.findById(idPeminjaman)
                .orElseThrow(() -> new DataTidakDitemukanException(
                        "Transaksi peminjaman " + idPeminjaman + " tidak ditemukan."));
    }

    private Depol verifikasiOtoritasDepol(Depol depol) {
        Depol depolSah = depolDao.find()
                .orElseThrow(() -> new AksesApprovalException(
                        "Entitas Depol yang sah belum terdaftar di sistem."));
        if (depol == null || isBlank(depol.getIdDepol())
                || !depolSah.getIdDepol().equals(depol.getIdDepol())) {
            throw new AksesApprovalException(
                    "Akses ditolak: hanya Depol yang sah (" + depolSah.getIdDepol()
                            + ") yang berhak menyetujui, menolak, atau memverifikasi pengembalian.");
        }
        return depolSah;
    }

    private Mahasiswa validasiMahasiswa(Mahasiswa mhs) {
        if (mhs == null || isBlank(mhs.getNim())) {
            throw new DataTidakDitemukanException("Data mahasiswa tidak valid.");
        }
        return mahasiswaDao.findByNim(mhs.getNim())
                .orElseThrow(() -> new DataTidakDitemukanException(
                        "Mahasiswa dengan NIM " + mhs.getNim() + " tidak ditemukan."));
    }

    private AlatOlahraga validasiAlat(AlatOlahraga alat) {
        if (alat == null || isBlank(alat.getKodeAlat())) {
            throw new DataTidakDitemukanException("Data alat olahraga tidak valid.");
        }
        return alatOlahragaDao.findByKode(alat.getKodeAlat())
                .orElseThrow(() -> new DataTidakDitemukanException(
                        "Alat olahraga dengan kode " + alat.getKodeAlat() + " tidak ditemukan."));
    }

    private Peminjaman validasiTransaksiAda(Peminjaman transaksi) {
        if (transaksi == null || isBlank(transaksi.getIdPeminjaman())) {
            throw new DataTidakDitemukanException("Data transaksi peminjaman tidak valid.");
        }
        return peminjamanDao.findById(transaksi.getIdPeminjaman())
                .orElseThrow(() -> new DataTidakDitemukanException(
                        "Transaksi peminjaman " + transaksi.getIdPeminjaman() + " tidak ditemukan."));
    }

    private void validasiRelasiEntitas(
            Peminjaman transaksi,
            Mahasiswa mhs,
            AlatOlahraga alat,
            Depol depol) {
        if (!Objects.equals(transaksi.getNim(), mhs.getNim())) {
            throw new AturanBisnisException(
                    "NIM pada transaksi tidak sesuai dengan mahasiswa yang bersangkutan.");
        }
        if (!Objects.equals(transaksi.getKodeAlat(), alat.getKodeAlat())) {
            throw new AturanBisnisException(
                    "Kode alat pada transaksi tidak sesuai dengan alat olahraga yang dipilih.");
        }
        if (!Objects.equals(transaksi.getIdDepol(), depol.getIdDepol())) {
            throw new AturanBisnisException(
                    "ID Depol pada transaksi tidak sesuai dengan Depol penyetuju.");
        }
    }

    private void validasiAturanPinjam(Peminjaman transaksi) {
        if (transaksi == null || isBlank(transaksi.getIdPeminjaman())) {
            throw new AturanBisnisException("ID peminjaman wajib diisi.");
        }
        if (transaksi.getJumlah() <= 0) {
            throw new AturanBisnisException("Jumlah alat yang dipinjam harus lebih dari 0.");
        }
        if (transaksi.getJumlah() > MAKS_JUMLAH_UNIT) {
            throw new AturanBisnisException(
                    "Jumlah pinjam maksimal adalah " + MAKS_JUMLAH_UNIT + " unit per transaksi.");
        }
        if (transaksi.getTanggalPinjam() == null || transaksi.getTanggalKembali() == null) {
            throw new AturanBisnisException("Tanggal pinjam dan tanggal kembali wajib diisi.");
        }
        if (transaksi.getTanggalKembali().isBefore(transaksi.getTanggalPinjam())) {
            throw new AturanBisnisException(
                    "Tanggal kembali tidak boleh lebih awal dari tanggal pinjam.");
        }
        long durasiHari = ChronoUnit.DAYS.between(
                transaksi.getTanggalPinjam(), transaksi.getTanggalKembali());
        if (durasiHari > MAKS_DURASI_HARI) {
            throw new AturanBisnisException(
                    "Durasi peminjaman maksimal adalah " + MAKS_DURASI_HARI + " hari.");
        }
    }

    private void validasiStatusTransaksi(
            Peminjaman transaksi,
            StatusPeminjaman statusDiharapkan,
            String aksi) {
        if (transaksi.getStatus() != statusDiharapkan) {
            throw new AturanBisnisException(
                    "Transaksi berstatus " + transaksi.getStatus()
                            + " tidak dapat " + aksi
                            + " (harus berstatus " + statusDiharapkan + ").");
        }
    }

    private void validasiKetersediaanStok(AlatOlahraga alat, int jumlahDiminta) {
        if (alat.getStokTersedia() < jumlahDiminta) {
            throw new StokAlatHabisException(
                    "Stok alat '" + alat.getNamaAlat() + "' tidak mencukupi. Tersedia: "
                            + alat.getStokTersedia() + ", diminta: " + jumlahDiminta + ".");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
