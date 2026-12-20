package id.ac.del.peminjamandepol.dao.memori;

import id.ac.del.peminjamandepol.dao.AlatOlahragaDao;
import id.ac.del.peminjamandepol.dao.PeminjamanDao;
import id.ac.del.peminjamandepol.exception.DataTidakDitemukanException;
import id.ac.del.peminjamandepol.model.Peminjaman;
import id.ac.del.peminjamandepol.model.StatusPeminjaman;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Implementasi PeminjamanDao berbasis memori untuk pengujian cepat tanpa database.
 */
public class PeminjamanDaoMemori implements PeminjamanDao {

    private final Map<String, Peminjaman> penyimpanan = new LinkedHashMap<>();
    private final AlatOlahragaDao alatOlahragaDao;

    public PeminjamanDaoMemori(AlatOlahragaDao alatOlahragaDao) {
        this.alatOlahragaDao = Objects.requireNonNull(alatOlahragaDao, "alatOlahragaDao wajib diisi");
    }

    @Override
    public Optional<Peminjaman> findById(String idPeminjaman) {
        Peminjaman p = penyimpanan.get(idPeminjaman);
        return p == null ? Optional.empty() : Optional.of(salin(p));
    }

    @Override
    public List<Peminjaman> findAll() {
        List<Peminjaman> hasil = new ArrayList<>();
        for (Peminjaman p : penyimpanan.values()) {
            hasil.add(salin(p));
        }
        return hasil;
    }

    @Override
    public List<Peminjaman> findByNim(String nim) {
        List<Peminjaman> hasil = new ArrayList<>();
        for (Peminjaman p : penyimpanan.values()) {
            if (Objects.equals(p.getNim(), nim)) {
                hasil.add(salin(p));
            }
        }
        return hasil;
    }

    @Override
    public List<Peminjaman> findByStatus(StatusPeminjaman status) {
        List<Peminjaman> hasil = new ArrayList<>();
        for (Peminjaman p : penyimpanan.values()) {
            if (p.getStatus() == status) {
                hasil.add(salin(p));
            }
        }
        return hasil;
    }

    @Override
    public void save(Peminjaman peminjaman) {
        penyimpanan.put(peminjaman.getIdPeminjaman(), salin(peminjaman));
    }

    @Override
    public void updateStatus(String idPeminjaman, StatusPeminjaman statusBaru) {
        Peminjaman p = penyimpanan.get(idPeminjaman);
        if (p == null) {
            throw new DataTidakDitemukanException(
                    "Transaksi peminjaman " + idPeminjaman + " tidak ditemukan.");
        }
        p.setStatus(statusBaru);
    }

    @Override
    public void updateStatusDanStok(
            String idPeminjaman,
            StatusPeminjaman statusBaru,
            String kodeAlat,
            int stokBaru) {
        Peminjaman p = penyimpanan.get(idPeminjaman);
        if (p == null) {
            throw new DataTidakDitemukanException(
                    "Transaksi peminjaman " + idPeminjaman + " tidak ditemukan.");
        }
        alatOlahragaDao.updateStok(kodeAlat, stokBaru);
        p.setStatus(statusBaru);
    }

    private Peminjaman salin(Peminjaman sumber) {
        return new Peminjaman(
                sumber.getIdPeminjaman(),
                sumber.getNim(),
                sumber.getKodeAlat(),
                sumber.getIdDepol(),
                sumber.getJumlah(),
                sumber.getTanggalPinjam(),
                sumber.getTanggalKembali(),
                sumber.getStatus());
    }
}
