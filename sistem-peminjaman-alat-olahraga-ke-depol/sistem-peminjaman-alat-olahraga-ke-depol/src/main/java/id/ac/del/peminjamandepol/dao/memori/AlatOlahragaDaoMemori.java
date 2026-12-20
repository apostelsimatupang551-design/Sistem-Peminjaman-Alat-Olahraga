package id.ac.del.peminjamandepol.dao.memori;

import id.ac.del.peminjamandepol.dao.AlatOlahragaDao;
import id.ac.del.peminjamandepol.exception.DataTidakDitemukanException;
import id.ac.del.peminjamandepol.model.AlatOlahraga;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implementasi AlatOlahragaDao berbasis memori untuk pengujian cepat dan mode tanpa database.
 */
public class AlatOlahragaDaoMemori implements AlatOlahragaDao {

    private final Map<String, AlatOlahraga> penyimpanan = new LinkedHashMap<>();

    public AlatOlahragaDaoMemori() {
    }

    public AlatOlahragaDaoMemori(Collection<AlatOlahraga> dataAwal) {
        if (dataAwal != null) {
            for (AlatOlahraga alat : dataAwal) {
                save(alat);
            }
        }
    }

    @Override
    public Optional<AlatOlahraga> findByKode(String kodeAlat) {
        AlatOlahraga alat = penyimpanan.get(kodeAlat);
        return alat == null ? Optional.empty() : Optional.of(salin(alat));
    }

    @Override
    public List<AlatOlahraga> findAll() {
        List<AlatOlahraga> hasil = new ArrayList<>();
        for (AlatOlahraga alat : penyimpanan.values()) {
            hasil.add(salin(alat));
        }
        return hasil;
    }

    @Override
    public void save(AlatOlahraga alat) {
        penyimpanan.put(alat.getKodeAlat(), salin(alat));
    }

    @Override
    public void updateStok(String kodeAlat, int stokBaru) {
        AlatOlahraga alat = penyimpanan.get(kodeAlat);
        if (alat == null) {
            throw new DataTidakDitemukanException(
                    "Alat olahraga dengan kode " + kodeAlat + " tidak ditemukan.");
        }
        alat.setStokTersedia(stokBaru);
    }

    private AlatOlahraga salin(AlatOlahraga sumber) {
        return new AlatOlahraga(
                sumber.getKodeAlat(),
                sumber.getNamaAlat(),
                sumber.getKategori(),
                sumber.getStokTersedia());
    }
}
