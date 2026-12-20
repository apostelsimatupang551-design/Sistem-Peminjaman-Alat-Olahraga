package id.ac.del.peminjamandepol.dao;

import id.ac.del.peminjamandepol.model.Mahasiswa;
import java.util.List;
import java.util.Optional;

/**
 * Kontrak akses data untuk entitas Mahasiswa.
 */
public interface MahasiswaDao {

    Optional<Mahasiswa> findByNim(String nim);

    List<Mahasiswa> findAll();

    void save(Mahasiswa mahasiswa);
}
