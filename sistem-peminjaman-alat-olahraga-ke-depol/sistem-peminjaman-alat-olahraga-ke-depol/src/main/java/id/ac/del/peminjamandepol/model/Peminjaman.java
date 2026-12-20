package id.ac.del.peminjamandepol.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Entitas transaksi Peminjaman yang menghubungkan Mahasiswa, AlatOlahraga, dan Depol.
 */
public class Peminjaman {

    private final String idPeminjaman;
    private final String nim;
    private final String kodeAlat;
    private final String idDepol;
    private int jumlah;
    private LocalDate tanggalPinjam;
    private LocalDate tanggalKembali;
    private StatusPeminjaman status;

    public Peminjaman(
            String idPeminjaman,
            String nim,
            String kodeAlat,
            String idDepol,
            int jumlah,
            LocalDate tanggalPinjam,
            LocalDate tanggalKembali,
            StatusPeminjaman status) {
        this.idPeminjaman = idPeminjaman;
        this.nim = nim;
        this.kodeAlat = kodeAlat;
        this.idDepol = idDepol;
        this.jumlah = jumlah;
        this.tanggalPinjam = tanggalPinjam;
        this.tanggalKembali = tanggalKembali;
        this.status = status;
    }

    public Peminjaman(
            String idPeminjaman,
            String nim,
            String kodeAlat,
            String idDepol,
            int jumlah,
            LocalDate tanggalPinjam,
            LocalDate tanggalKembali) {
        this(idPeminjaman, nim, kodeAlat, idDepol, jumlah, tanggalPinjam, tanggalKembali, StatusPeminjaman.DIAJUKAN);
    }

    public String getIdPeminjaman() {
        return idPeminjaman;
    }

    public String getNim() {
        return nim;
    }

    public String getKodeAlat() {
        return kodeAlat;
    }

    public String getIdDepol() {
        return idDepol;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        this.jumlah = jumlah;
    }

    public LocalDate getTanggalPinjam() {
        return tanggalPinjam;
    }

    public void setTanggalPinjam(LocalDate tanggalPinjam) {
        this.tanggalPinjam = tanggalPinjam;
    }

    public LocalDate getTanggalKembali() {
        return tanggalKembali;
    }

    public void setTanggalKembali(LocalDate tanggalKembali) {
        this.tanggalKembali = tanggalKembali;
    }

    public StatusPeminjaman getStatus() {
        return status;
    }

    public void setStatus(StatusPeminjaman status) {
        this.status = status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Peminjaman that)) {
            return false;
        }
        return Objects.equals(idPeminjaman, that.idPeminjaman);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idPeminjaman);
    }

    @Override
    public String toString() {
        return "Peminjaman{idPeminjaman='" + idPeminjaman + "', nim='" + nim
                + "', kodeAlat='" + kodeAlat + "', idDepol='" + idDepol
                + "', jumlah=" + jumlah + ", tanggalPinjam=" + tanggalPinjam
                + ", tanggalKembali=" + tanggalKembali + ", status=" + status + "}";
    }
}
