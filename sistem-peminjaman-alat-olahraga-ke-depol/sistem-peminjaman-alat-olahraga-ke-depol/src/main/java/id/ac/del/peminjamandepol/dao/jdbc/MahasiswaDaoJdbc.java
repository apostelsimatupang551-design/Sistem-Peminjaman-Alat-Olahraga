package id.ac.del.peminjamandepol.dao.jdbc;

import id.ac.del.peminjamandepol.dao.MahasiswaDao;
import id.ac.del.peminjamandepol.exception.DataAksesException;
import id.ac.del.peminjamandepol.model.Mahasiswa;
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
 * Implementasi MahasiswaDao menggunakan JDBC PostgreSQL dengan PreparedStatement.
 */
public class MahasiswaDaoJdbc implements MahasiswaDao {

    private static final String SQL_FIND_BY_NIM =
            "SELECT nim, nama, prodi, no_telepon FROM mahasiswa WHERE nim = ?";
    private static final String SQL_FIND_ALL =
            "SELECT nim, nama, prodi, no_telepon FROM mahasiswa ORDER BY nim";
    private static final String SQL_UPSERT =
            "INSERT INTO mahasiswa (nim, nama, prodi, no_telepon) VALUES (?, ?, ?, ?) "
                    + "ON CONFLICT (nim) DO UPDATE SET nama = EXCLUDED.nama, "
                    + "prodi = EXCLUDED.prodi, no_telepon = EXCLUDED.no_telepon";

    private final KoneksiDatabase koneksiDatabase;

    public MahasiswaDaoJdbc(KoneksiDatabase koneksiDatabase) {
        this.koneksiDatabase = Objects.requireNonNull(koneksiDatabase, "koneksiDatabase wajib diisi");
    }

    @Override
    public Optional<Mahasiswa> findByNim(String nim) {
        try (Connection conn = koneksiDatabase.getConnection();
                PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_NIM)) {
            ps.setString(1, nim);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari mahasiswa dengan NIM " + nim + ".", e);
        }
    }

    @Override
    public List<Mahasiswa> findAll() {
        List<Mahasiswa> hasil = new ArrayList<>();
        try (Connection conn = koneksiDatabase.getConnection();
                PreparedStatement ps = conn.prepareStatement(SQL_FIND_ALL);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(mapRow(rs));
            }
            return hasil;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mengambil daftar mahasiswa.", e);
        }
    }

    @Override
    public void save(Mahasiswa mahasiswa) {
        try (Connection conn = koneksiDatabase.getConnection();
                PreparedStatement ps = conn.prepareStatement(SQL_UPSERT)) {
            ps.setString(1, mahasiswa.getNim());
            ps.setString(2, mahasiswa.getNama());
            ps.setString(3, mahasiswa.getProdi());
            ps.setString(4, mahasiswa.getNoTelepon());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException(
                    "Gagal menyimpan data mahasiswa dengan NIM " + mahasiswa.getNim() + ".", e);
        }
    }

    private Mahasiswa mapRow(ResultSet rs) throws SQLException {
        return new Mahasiswa(
                rs.getString("nim"),
                rs.getString("nama"),
                rs.getString("prodi"),
                rs.getString("no_telepon"));
    }
}
