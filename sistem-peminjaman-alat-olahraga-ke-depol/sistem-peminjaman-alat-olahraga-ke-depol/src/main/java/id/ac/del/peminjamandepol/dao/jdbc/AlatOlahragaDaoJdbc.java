package id.ac.del.peminjamandepol.dao.jdbc;

import id.ac.del.peminjamandepol.dao.AlatOlahragaDao;
import id.ac.del.peminjamandepol.exception.DataAksesException;
import id.ac.del.peminjamandepol.exception.DataTidakDitemukanException;
import id.ac.del.peminjamandepol.model.AlatOlahraga;
import id.ac.del.peminjamandepol.util.KoneksiDatabase;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Implementasi AlatOlahragaDao menggunakan JDBC PostgreSQL dengan PreparedStatement.
 */
public class AlatOlahragaDaoJdbc implements AlatOlahragaDao {

    private static final String SQL_FIND_BY_KODE =
            "SELECT kode_alat, nama_alat, kategori, stok_tersedia FROM alat_olahraga WHERE kode_alat = ?";
    private static final String SQL_FIND_ALL =
            "SELECT kode_alat, nama_alat, kategori, stok_tersedia FROM alat_olahraga ORDER BY kode_alat";
    private static final String SQL_UPSERT =
            "INSERT INTO alat_olahraga (kode_alat, nama_alat, kategori, stok_tersedia) VALUES (?, ?, ?, ?) "
                    + "ON CONFLICT (kode_alat) DO UPDATE SET nama_alat = EXCLUDED.nama_alat, "
                    + "kategori = EXCLUDED.kategori, stok_tersedia = EXCLUDED.stok_tersedia";
    private static final String SQL_UPDATE_STOK =
            "UPDATE alat_olahraga SET stok_tersedia = ? WHERE kode_alat = ?";

    private final KoneksiDatabase koneksiDatabase;

    public AlatOlahragaDaoJdbc(KoneksiDatabase koneksiDatabase) {
        this.koneksiDatabase = Objects.requireNonNull(koneksiDatabase, "koneksiDatabase wajib diisi");
    }

    @Override
    public Optional<AlatOlahraga> findByKode(String kodeAlat) {
        try (Connection conn = koneksiDatabase.getConnection();
                PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_KODE)) {
            ps.setString(1, kodeAlat);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari alat olahraga dengan kode " + kodeAlat + ".", e);
        }
    }

    @Override
    public List<AlatOlahraga> findAll() {
        List<AlatOlahraga> hasil = new ArrayList<>();
        try (Connection conn = koneksiDatabase.getConnection();
                PreparedStatement ps = conn.prepareStatement(SQL_FIND_ALL);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(mapRow(rs));
            }
            return hasil;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mengambil daftar alat olahraga.", e);
        }
    }

    @Override
    public void save(AlatOlahraga alat) {
        try (Connection conn = koneksiDatabase.getConnection();
                PreparedStatement ps = conn.prepareStatement(SQL_UPSERT)) {
            ps.setString(1, alat.getKodeAlat());
            ps.setString(2, alat.getNamaAlat());
            ps.setString(3, alat.getKategori());
            ps.setInt(4, alat.getStokTersedia());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException(
                    "Gagal menyimpan alat olahraga dengan kode " + alat.getKodeAlat() + ".", e);
        }
    }

    @Override
    public void updateStok(String kodeAlat, int stokBaru) {
        try (Connection conn = koneksiDatabase.getConnection();
                PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_STOK)) {
            ps.setInt(1, stokBaru);
            ps.setString(2, kodeAlat);
            int updated = ps.executeUpdate();
            if (updated == 0) {
                throw new DataTidakDitemukanException(
                        "Alat olahraga dengan kode " + kodeAlat + " tidak ditemukan.");
            }
        } catch (SQLException e) {
            throw new DataAksesException(
                    "Gagal memperbarui stok alat olahraga " + kodeAlat + ".", e);
        }
    }

    private AlatOlahraga mapRow(ResultSet rs) throws SQLException {
        return new AlatOlahraga(
                rs.getString("kode_alat"),
                rs.getString("nama_alat"),
                rs.getString("kategori"),
                rs.getInt("stok_tersedia"));
    }
}
