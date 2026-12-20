package id.ac.del.peminjamandepol.dao.memori;

import id.ac.del.peminjamandepol.dao.DepolDao;
import id.ac.del.peminjamandepol.model.Depol;
import java.util.Optional;

/**
 * Implementasi DepolDao berbasis memori yang menyimpan satu entitas Depol tunggal.
 */
public class DepolDaoMemori implements DepolDao {

    private final Depol depol;

    public DepolDaoMemori() {
        this(new Depol("DEPOL-01", "Budi Santoso", "Ketua Depol IT Del", "081260001122"));
    }

    public DepolDaoMemori(Depol depol) {
        this.depol = depol == null ? null : new Depol(
                depol.getIdDepol(),
                depol.getNamaPetugas(),
                depol.getJabatan(),
                depol.getKontakDepol());
    }

    @Override
    public Optional<Depol> find() {
        if (depol == null) {
            return Optional.empty();
        }
        return Optional.of(new Depol(
                depol.getIdDepol(),
                depol.getNamaPetugas(),
                depol.getJabatan(),
                depol.getKontakDepol()));
    }
}
