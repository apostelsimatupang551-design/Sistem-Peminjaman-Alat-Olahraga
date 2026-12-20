package id.ac.del.peminjamandepol.dao;

import id.ac.del.peminjamandepol.model.Depol;
import java.util.Optional;

/**
 * Kontrak akses data untuk entitas tunggal Depol (Single Approver).
 * Hanya memiliki method find() karena entitas Depol bersifat tunggal.
 */
public interface DepolDao {

    Optional<Depol> find();
}
