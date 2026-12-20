package id.ac.del.peminjamandepol;

import id.ac.del.peminjamandepol.controller.PeminjamanController;
import id.ac.del.peminjamandepol.dao.AlatOlahragaDao;
import id.ac.del.peminjamandepol.dao.DepolDao;
import id.ac.del.peminjamandepol.dao.MahasiswaDao;
import id.ac.del.peminjamandepol.dao.PeminjamanDao;
import id.ac.del.peminjamandepol.dao.jdbc.AlatOlahragaDaoJdbc;
import id.ac.del.peminjamandepol.dao.jdbc.DepolDaoJdbc;
import id.ac.del.peminjamandepol.dao.jdbc.MahasiswaDaoJdbc;
import id.ac.del.peminjamandepol.dao.jdbc.PeminjamanDaoJdbc;
import id.ac.del.peminjamandepol.dao.memori.AlatOlahragaDaoMemori;
import id.ac.del.peminjamandepol.dao.memori.DepolDaoMemori;
import id.ac.del.peminjamandepol.dao.memori.MahasiswaDaoMemori;
import id.ac.del.peminjamandepol.dao.memori.PeminjamanDaoMemori;
import id.ac.del.peminjamandepol.exception.DataAksesException;
import id.ac.del.peminjamandepol.model.AlatOlahraga;
import id.ac.del.peminjamandepol.model.Depol;
import id.ac.del.peminjamandepol.model.Mahasiswa;
import id.ac.del.peminjamandepol.model.PeminjamanService;
import id.ac.del.peminjamandepol.util.KoneksiDatabase;
import id.ac.del.peminjamandepol.view.PeminjamanConsoleView;
import id.ac.del.peminjamandepol.view.PeminjamanView;
import java.util.List;
import java.util.Scanner;

/**
 * Titik masuk aplikasi Sistem Peminjaman Alat Olahraga ke Depol (IT Del).
 * Merakit seluruh komponen MVC + DAO dan menyediakan pilihan mode Memori atau JDBC PostgreSQL.
 */
public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        PeminjamanView view = new PeminjamanConsoleView(scanner);

        view.tampilkanPesan("Pilih mode penyimpanan data:");
        System.out.println("1. Mode Memori (tanpa database, menggunakan data awal IT Del)");
        System.out.println("2. Mode JDBC PostgreSQL (menggunakan db.properties)");
        String pilihanMode = view.bacaInput("Pilihan mode [1/2]: ");

        try {
            PeminjamanService service = "2".equals(pilihanMode)
                    ? rakitServiceJdbc()
                    : rakitServiceMemori();

            PeminjamanController controller = new PeminjamanController(service, view);
            controller.jalankan();
        } catch (DataAksesException e) {
            view.tampilkanError("Kesalahan akses data: " + e.getMessage());
        }
    }

    private static PeminjamanService rakitServiceJdbc() {
        KoneksiDatabase koneksi = new KoneksiDatabase();
        MahasiswaDao mahasiswaDao = new MahasiswaDaoJdbc(koneksi);
        AlatOlahragaDao alatOlahragaDao = new AlatOlahragaDaoJdbc(koneksi);
        DepolDao depolDao = new DepolDaoJdbc(koneksi);
        PeminjamanDao peminjamanDao = new PeminjamanDaoJdbc(koneksi);
        return new PeminjamanService(mahasiswaDao, alatOlahragaDao, depolDao, peminjamanDao);
    }

    private static PeminjamanService rakitServiceMemori() {
        MahasiswaDao mahasiswaDao = new MahasiswaDaoMemori(List.of(
                new Mahasiswa("41425010", "Apostel Mangara Simatupang", "D3 Teknologi Informasi", "081234560001"),
                new Mahasiswa("41425047", "Josua Renanta Sitorus", "D3 Teknologi Informasi", "081234560002"),
                new Mahasiswa("41425025", "Debora Angelika Saragi", "D3 Teknologi Informasi", "081234560003")
        ));
        AlatOlahragaDao alatOlahragaDao = new AlatOlahragaDaoMemori(List.of(
                new AlatOlahraga("ALT-01", "Bola Futsal Molten", "Futsal", 6),
                new AlatOlahraga("ALT-02", "Raket Badminton Yonex", "Badminton", 8),
                new AlatOlahraga("ALT-03", "Net Voli Standar", "Voli", 3),
                new AlatOlahraga("ALT-04", "Bola Basket Spalding", "Basket", 5),
                new AlatOlahraga("ALT-05", "Shuttlecock Tabung", "Badminton", 10)
        ));
        DepolDao depolDao = new DepolDaoMemori(
                new Depol("DEPOL-01", "Budi Santoso", "Ketua Depol IT Del", "081260001122"));
        PeminjamanDao peminjamanDao = new PeminjamanDaoMemori(alatOlahragaDao);
        return new PeminjamanService(mahasiswaDao, alatOlahragaDao, depolDao, peminjamanDao);
    }
}
