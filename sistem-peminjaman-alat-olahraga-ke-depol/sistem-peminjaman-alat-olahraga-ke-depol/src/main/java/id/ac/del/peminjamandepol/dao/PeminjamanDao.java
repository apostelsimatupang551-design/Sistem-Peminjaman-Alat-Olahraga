package id.ac.del.peminjamandepol.dao;

import id.ac.del.peminjamandepol.model.Peminjaman;
import id.ac.del.peminjamandepol.model.StatusPeminjaman;
import java.util.List;
import java.util.Optional;

/**
 * Kontrak akses data untuk transaksi Peminjaman.
 */
public interface PeminjamanDao {

    Optional<Peminjaman> findById(String idPeminjaman);

    List<Peminjaman> findAll();

    List<Peminjaman> findByNim(String nim);

    List<Peminjaman> findByStatus(StatusPeminjaman status);

    void save(Peminjaman peminjaman);

    void updateStatus(String idPeminjaman, StatusPeminjaman statusBaru);

    void updateStatusDanStok(
            String idPeminjaman,
            StatusPeminjaman statusBaru,
            String kodeAlat,
            int stokBaru);
}
