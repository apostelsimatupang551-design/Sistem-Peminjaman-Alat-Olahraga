package id.ac.del.peminjamandepol.dao;

import id.ac.del.peminjamandepol.model.AlatOlahraga;
import java.util.List;
import java.util.Optional;

/**
 * Kontrak akses data untuk entitas AlatOlahraga.
 */
public interface AlatOlahragaDao {

    Optional<AlatOlahraga> findByKode(String kodeAlat);

    List<AlatOlahraga> findAll();

    void save(AlatOlahraga alat);

    void updateStok(String kodeAlat, int stokBaru);
}
