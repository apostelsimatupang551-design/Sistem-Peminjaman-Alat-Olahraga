package id.ac.del.peminjamandepol.dao.memori;

import id.ac.del.peminjamandepol.dao.MahasiswaDao;
import id.ac.del.peminjamandepol.model.Mahasiswa;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implementasi MahasiswaDao berbasis memori untuk pengujian cepat dan mode tanpa database.
 */
public class MahasiswaDaoMemori implements MahasiswaDao {

    private final Map<String, Mahasiswa> penyimpanan = new LinkedHashMap<>();

    public MahasiswaDaoMemori() {
    }

    public MahasiswaDaoMemori(Collection<Mahasiswa> dataAwal) {
        if (dataAwal != null) {
            for (Mahasiswa mhs : dataAwal) {
                save(mhs);
            }
        }
    }

    @Override
    public Optional<Mahasiswa> findByNim(String nim) {
        Mahasiswa mhs = penyimpanan.get(nim);
        return mhs == null ? Optional.empty() : Optional.of(salin(mhs));
    }

    @Override
    public List<Mahasiswa> findAll() {
        List<Mahasiswa> hasil = new ArrayList<>();
        for (Mahasiswa mhs : penyimpanan.values()) {
            hasil.add(salin(mhs));
        }
        return hasil;
    }

    @Override
    public void save(Mahasiswa mahasiswa) {
        penyimpanan.put(mahasiswa.getNim(), salin(mahasiswa));
    }

    private Mahasiswa salin(Mahasiswa sumber) {
        return new Mahasiswa(
                sumber.getNim(),
                sumber.getNama(),
                sumber.getProdi(),
                sumber.getNoTelepon());
    }
}
