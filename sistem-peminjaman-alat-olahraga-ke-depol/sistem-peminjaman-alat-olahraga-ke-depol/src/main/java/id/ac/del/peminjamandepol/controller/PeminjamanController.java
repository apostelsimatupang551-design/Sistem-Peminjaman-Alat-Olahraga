package id.ac.del.peminjamandepol.controller;

import id.ac.del.peminjamandepol.exception.AksesApprovalException;
import id.ac.del.peminjamandepol.exception.AturanBisnisException;
import id.ac.del.peminjamandepol.exception.DataAksesException;
import id.ac.del.peminjamandepol.exception.DataTidakDitemukanException;
import id.ac.del.peminjamandepol.exception.StokAlatHabisException;
import id.ac.del.peminjamandepol.model.AlatOlahraga;
import id.ac.del.peminjamandepol.model.Depol;
import id.ac.del.peminjamandepol.model.Mahasiswa;
import id.ac.del.peminjamandepol.model.Peminjaman;
import id.ac.del.peminjamandepol.model.PeminjamanService;
import id.ac.del.peminjamandepol.model.StatusPeminjaman;
import id.ac.del.peminjamandepol.view.PeminjamanView;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

/**
 * Controller pada arsitektur MVC yang memvalidasi format input pengguna,
 * memanggil PeminjamanService, dan meneruskan hasil maupun galat ke PeminjamanView.
 */
public class PeminjamanController {

    public static final String DEFAULT_PIN_DEPOL = "123456";

    private final PeminjamanService service;
    private final PeminjamanView view;
    private final String pinDepol;
    private final Supplier<String> idGenerator;

    public PeminjamanController(PeminjamanService service, PeminjamanView view) {
        this(service, view, DEFAULT_PIN_DEPOL, buatIdGeneratorDefault(service));
    }

    public PeminjamanController(
            PeminjamanService service,
            PeminjamanView view,
            String pinDepol,
            Supplier<String> idGenerator) {
        this.service = Objects.requireNonNull(service, "service wajib diisi");
        this.view = Objects.requireNonNull(view, "view wajib diisi");
        this.pinDepol = Objects.requireNonNull(pinDepol, "pinDepol wajib diisi");
        this.idGenerator = Objects.requireNonNull(idGenerator, "idGenerator wajib diisi");
    }

    private static Supplier<String> buatIdGeneratorDefault(PeminjamanService service) {
        AtomicInteger counter = new AtomicInteger(service.daftarPeminjaman().size());
        return () -> String.format("PMJ-%03d", counter.incrementAndGet());
    }

    /**
     * Menjalankan loop interaktif menu utama sampai pengguna memilih keluar.
     */
    public void jalankan() {
        boolean berjalan = true;
        while (berjalan) {
            view.tampilkanMenuUtama();
            String pilihan = view.bacaInput("Pilih menu: ");
            switch (pilihan) {
                case "1" -> masukMenuMahasiswa();
                case "2" -> masukMenuDepol();
                case "0" -> {
                    view.tampilkanPesan("Terima kasih telah menggunakan layanan Depol IT Del.");
                    berjalan = false;
                }
                default -> view.tampilkanError("Pilihan menu tidak valid. Pilih 0, 1, atau 2.");
            }
        }
    }

    private void masukMenuMahasiswa() {
        String nim = view.bacaInput("Masukkan NIM Mahasiswa: ");
        if (nim.isBlank()) {
            view.tampilkanError("NIM tidak boleh kosong.");
            return;
        }
        Mahasiswa mhs;
        try {
            mhs = service.cariMahasiswa(nim);
        } catch (DataTidakDitemukanException | DataAksesException e) {
            view.tampilkanError(e.getMessage());
            return;
        }

        boolean kembali = false;
        while (!kembali) {
            view.tampilkanMenuMahasiswa(mhs.getNim(), mhs.getNama());
            String pilihan = view.bacaInput("Pilih aksi Mahasiswa: ");
            switch (pilihan) {
                case "1" -> tanganiLihatAlat();
                case "2" -> tanganiAjukanPinjam(mhs);
                case "3" -> tanganiLihatRiwayatMahasiswa(mhs);
                case "4" -> tanganiKembalikanDariMahasiswa(mhs);
                case "0" -> kembali = true;
                default -> view.tampilkanError("Pilihan aksi Mahasiswa tidak valid.");
            }
        }
    }

    private void masukMenuDepol() {
        String idDepol = view.bacaInput("Masukkan ID Depol: ");
        String pin = view.bacaInput("Masukkan PIN Akses Depol: ");
        if (idDepol.isBlank() || pin.isBlank()) {
            view.tampilkanError("ID Depol dan PIN wajib diisi.");
            return;
        }

        Depol depolTerdaftar;
        try {
            depolTerdaftar = service.cariDepol();
        } catch (DataTidakDitemukanException | DataAksesException e) {
            view.tampilkanError(e.getMessage());
            return;
        }

        if (!depolTerdaftar.getIdDepol().equals(idDepol) || !pinDepol.equals(pin)) {
            view.tampilkanError("Akses ditolak: ID Depol atau PIN tidak sesuai.");
            return;
        }

        boolean kembali = false;
        while (!kembali) {
            view.tampilkanMenuDepol(depolTerdaftar);
            String pilihan = view.bacaInput("Pilih aksi Depol: ");
            switch (pilihan) {
                case "1" -> tanganiLihatPengajuan();
                case "2" -> tanganiApprovePinjam(depolTerdaftar);
                case "3" -> tanganiTolakPinjam(depolTerdaftar);
                case "4" -> tanganiVerifikasiKembali(depolTerdaftar);
                case "0" -> kembali = true;
                default -> view.tampilkanError("Pilihan aksi Depol tidak valid.");
            }
        }
    }

    private void tanganiLihatAlat() {
        try {
            view.tampilkanDaftarAlat(service.daftarAlat());
        } catch (DataAksesException e) {
            view.tampilkanError(e.getMessage());
        }
    }

    private void tanganiAjukanPinjam(Mahasiswa mhs) {
        try {
            view.tampilkanDaftarAlat(service.daftarAlat());
            String kodeAlat = view.bacaInput("Masukkan Kode Alat: ");
            if (kodeAlat.isBlank()) {
                view.tampilkanError("Kode alat tidak boleh kosong.");
                return;
            }

            Integer jumlah = parseIntegerPositif(view.bacaInput("Masukkan Jumlah Pinjam: "));
            if (jumlah == null) {
                return;
            }

            LocalDate tanggalPinjam = parseTanggal(
                    view.bacaInput("Masukkan Tanggal Pinjam (yyyy-MM-dd): "),
                    "tanggal pinjam");
            if (tanggalPinjam == null) {
                return;
            }

            LocalDate tanggalKembali = parseTanggal(
                    view.bacaInput("Masukkan Tanggal Kembali (yyyy-MM-dd): "),
                    "tanggal kembali");
            if (tanggalKembali == null) {
                return;
            }

            AlatOlahraga alat = service.cariAlat(kodeAlat);
            Depol depol = service.cariDepol();
            String idPeminjaman = idGenerator.get();

            Peminjaman transaksi = new Peminjaman(
                    idPeminjaman,
                    mhs.getNim(),
                    alat.getKodeAlat(),
                    depol.getIdDepol(),
                    jumlah,
                    tanggalPinjam,
                    tanggalKembali,
                    StatusPeminjaman.DIAJUKAN);

            Peminjaman hasil = service.ajukanPeminjaman(mhs, alat, depol, transaksi);
            view.tampilkanPesan("Pengajuan peminjaman berhasil dicatat dengan status DIAJUKAN.");
            view.tampilkanDetailPeminjaman(hasil);
        } catch (DataTidakDitemukanException | AturanBisnisException
                | StokAlatHabisException | DataAksesException e) {
            view.tampilkanError(e.getMessage());
        }
    }

    private void tanganiLihatRiwayatMahasiswa(Mahasiswa mhs) {
        try {
            List<Peminjaman> riwayat = service.daftarPeminjamanByMahasiswa(mhs.getNim());
            view.tampilkanDaftarPeminjaman(riwayat);
        } catch (DataAksesException e) {
            view.tampilkanError(e.getMessage());
        }
    }

    private void tanganiKembalikanDariMahasiswa(Mahasiswa mhs) {
        try {
            List<Peminjaman> disetujui = service.daftarPeminjamanByMahasiswa(mhs.getNim())
                    .stream()
                    .filter(p -> p.getStatus() == StatusPeminjaman.DISETUJUI)
                    .toList();
            view.tampilkanDaftarPeminjaman(disetujui);

            String idPeminjaman = view.bacaInput("Masukkan ID Peminjaman yang dikembalikan: ");
            if (idPeminjaman.isBlank()) {
                view.tampilkanError("ID peminjaman tidak boleh kosong.");
                return;
            }

            String idDepolVerifikator = view.bacaInput("Masukkan ID Depol Verifikator: ");
            if (idDepolVerifikator.isBlank()) {
                view.tampilkanError("ID Depol verifikator wajib diisi.");
                return;
            }

            Peminjaman transaksi = service.cariPeminjaman(idPeminjaman);
            if (!mhs.getNim().equals(transaksi.getNim())) {
                view.tampilkanError("Transaksi tersebut bukan milik NIM " + mhs.getNim() + ".");
                return;
            }

            AlatOlahraga alat = service.cariAlat(transaksi.getKodeAlat());
            Depol depolInput = new Depol(idDepolVerifikator, "", "", "");
            Peminjaman hasil = service.kembalikanAlat(mhs, alat, depolInput, transaksi);
            view.tampilkanPesan("Pengembalian alat berhasil diverifikasi Depol.");
            view.tampilkanDetailPeminjaman(hasil);
        } catch (AksesApprovalException | DataTidakDitemukanException
                | AturanBisnisException | DataAksesException e) {
            view.tampilkanError(e.getMessage());
        }
    }

    private void tanganiLihatPengajuan() {
        try {
            view.tampilkanDaftarPeminjaman(service.daftarPeminjaman());
        } catch (DataAksesException e) {
            view.tampilkanError(e.getMessage());
        }
    }

    private void tanganiApprovePinjam(Depol depol) {
        tanganiKeputusanDepol(depol, true);
    }

    private void tanganiTolakPinjam(Depol depol) {
        tanganiKeputusanDepol(depol, false);
    }

    private void tanganiKeputusanDepol(Depol depol, boolean setujui) {
        try {
            view.tampilkanDaftarPeminjaman(service.daftarPeminjamanByStatus(StatusPeminjaman.DIAJUKAN));
            String idPeminjaman = view.bacaInput("Masukkan ID Peminjaman: ");
            if (idPeminjaman.isBlank()) {
                view.tampilkanError("ID peminjaman tidak boleh kosong.");
                return;
            }

            Peminjaman transaksi = service.cariPeminjaman(idPeminjaman);
            Mahasiswa mhs = service.cariMahasiswa(transaksi.getNim());
            AlatOlahraga alat = service.cariAlat(transaksi.getKodeAlat());

            Peminjaman hasil = setujui
                    ? service.approvePeminjaman(depol, transaksi, mhs, alat)
                    : service.tolakPeminjaman(depol, transaksi, mhs, alat);

            String pesan = setujui
                    ? "Peminjaman berhasil disetujui dan stok alat telah dikurangi."
                    : "Peminjaman telah ditolak tanpa mengubah stok alat.";
            view.tampilkanPesan(pesan);
            view.tampilkanDetailPeminjaman(hasil);
        } catch (AksesApprovalException | DataTidakDitemukanException
                | AturanBisnisException | StokAlatHabisException | DataAksesException e) {
            view.tampilkanError(e.getMessage());
        }
    }

    private void tanganiVerifikasiKembali(Depol depol) {
        try {
            view.tampilkanDaftarPeminjaman(service.daftarPeminjamanByStatus(StatusPeminjaman.DISETUJUI));
            String idPeminjaman = view.bacaInput("Masukkan ID Peminjaman yang diverifikasi kembali: ");
            if (idPeminjaman.isBlank()) {
                view.tampilkanError("ID peminjaman tidak boleh kosong.");
                return;
            }

            Peminjaman transaksi = service.cariPeminjaman(idPeminjaman);
            Mahasiswa mhs = service.cariMahasiswa(transaksi.getNim());
            AlatOlahraga alat = service.cariAlat(transaksi.getKodeAlat());

            Peminjaman hasil = service.kembalikanAlat(mhs, alat, depol, transaksi);
            view.tampilkanPesan("Pengembalian alat diverifikasi dan stok telah ditambahkan kembali.");
            view.tampilkanDetailPeminjaman(hasil);
        } catch (AksesApprovalException | DataTidakDitemukanException
                | AturanBisnisException | DataAksesException e) {
            view.tampilkanError(e.getMessage());
        }
    }

    private Integer parseIntegerPositif(String raw) {
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            view.tampilkanError("Format jumlah harus berupa bilangan bulat.");
            return null;
        }
    }

    private LocalDate parseTanggal(String raw, String label) {
        try {
            return LocalDate.parse(raw);
        } catch (DateTimeParseException e) {
            view.tampilkanError("Format " + label + " tidak valid. Gunakan format yyyy-MM-dd.");
            return null;
        }
    }
}
