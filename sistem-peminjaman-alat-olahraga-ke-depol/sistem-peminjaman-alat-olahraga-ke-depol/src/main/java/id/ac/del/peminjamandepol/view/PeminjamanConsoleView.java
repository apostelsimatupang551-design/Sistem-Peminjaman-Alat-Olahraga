package id.ac.del.peminjamandepol.view;

import id.ac.del.peminjamandepol.model.AlatOlahraga;
import id.ac.del.peminjamandepol.model.Depol;
import id.ac.del.peminjamandepol.model.Peminjaman;
import java.util.List;
import java.util.Scanner;

/**
 * Implementasi View berbasis konsol interaktif untuk Mahasiswa dan Depol IT Del.
 */
public class PeminjamanConsoleView implements PeminjamanView {

    private final Scanner scanner;

    public PeminjamanConsoleView() {
        this(new Scanner(System.in));
    }

    public PeminjamanConsoleView(Scanner scanner) {
        this.scanner = scanner;
    }

    @Override
    public String bacaInput(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            return "";
        }
        return scanner.nextLine().trim();
    }

    @Override
    public void tampilkanPesan(String pesan) {
        System.out.println("[INFO] " + pesan);
    }

    @Override
    public void tampilkanError(String pesanError) {
        System.out.println("[ERROR] " + pesanError);
    }

    @Override
    public void tampilkanMenuUtama() {
        System.out.println();
        System.out.println("=== SISTEM PEMINJAMAN ALAT OLAHRAGA KE DEPOL (IT DEL) ===");
        System.out.println("1. Menu Mahasiswa");
        System.out.println("2. Menu Depol (Single Approver)");
        System.out.println("0. Keluar");
    }

    @Override
    public void tampilkanMenuMahasiswa(String nim, String nama) {
        System.out.println();
        System.out.println("--- MENU MAHASISWA (" + nim + " - " + nama + ") ---");
        System.out.println("1. Lihat Daftar Alat Olahraga (lihatAlat)");
        System.out.println("2. Ajukan Peminjaman Alat (ajukanPinjam)");
        System.out.println("3. Lihat Riwayat Peminjaman Saya");
        System.out.println("4. Kembalikan Alat dengan Verifikasi Depol (kembalikanAlat)");
        System.out.println("0. Kembali ke Menu Utama");
    }

    @Override
    public void tampilkanMenuDepol(Depol depol) {
        System.out.println();
        System.out.println("--- MENU DEPOL SINGLE APPROVER ("
                + depol.getIdDepol() + " - " + depol.getNamaPetugas() + ") ---");
        System.out.println("1. Lihat Daftar Pengajuan & Transaksi (lihatPengajuan)");
        System.out.println("2. Setujui Peminjaman (approvePinjam)");
        System.out.println("3. Tolak Peminjaman (tolakPinjam)");
        System.out.println("4. Verifikasi Pengembalian Alat (verifikasiKembali)");
        System.out.println("0. Kembali ke Menu Utama");
    }

    @Override
    public void tampilkanDaftarAlat(List<AlatOlahraga> daftarAlat) {
        System.out.println();
        System.out.println("--- DAFTAR ALAT OLAHRAGA DEPOL ---");
        if (daftarAlat.isEmpty()) {
            System.out.println("(Belum ada data alat olahraga)");
            return;
        }
        System.out.printf("%-10s %-28s %-15s %s%n", "KODE", "NAMA ALAT", "KATEGORI", "STOK");
        for (AlatOlahraga alat : daftarAlat) {
            System.out.printf(
                    "%-10s %-28s %-15s %d%n",
                    alat.getKodeAlat(),
                    alat.getNamaAlat(),
                    alat.getKategori(),
                    alat.getStokTersedia());
        }
    }

    @Override
    public void tampilkanDaftarPeminjaman(List<Peminjaman> daftarPeminjaman) {
        System.out.println();
        System.out.println("--- DAFTAR TRANSAKSI PEMINJAMAN ---");
        if (daftarPeminjaman.isEmpty()) {
            System.out.println("(Belum ada transaksi peminjaman)");
            return;
        }
        System.out.printf(
                "%-12s %-12s %-10s %-10s %-6s %-12s %-12s %s%n",
                "ID", "NIM", "KODE ALAT", "ID DEPOL", "JML", "TGL PINJAM", "TGL KEMBALI", "STATUS");
        for (Peminjaman p : daftarPeminjaman) {
            System.out.printf(
                    "%-12s %-12s %-10s %-10s %-6d %-12s %-12s %s%n",
                    p.getIdPeminjaman(),
                    p.getNim(),
                    p.getKodeAlat(),
                    p.getIdDepol(),
                    p.getJumlah(),
                    p.getTanggalPinjam(),
                    p.getTanggalKembali(),
                    p.getStatus());
        }
    }

    @Override
    public void tampilkanDetailPeminjaman(Peminjaman p) {
        System.out.println("Detail Transaksi -> ID: " + p.getIdPeminjaman()
                + " | NIM: " + p.getNim()
                + " | Alat: " + p.getKodeAlat()
                + " | Jumlah: " + p.getJumlah()
                + " | Pinjam: " + p.getTanggalPinjam()
                + " | Kembali: " + p.getTanggalKembali()
                + " | Status: " + p.getStatus());
    }
}
