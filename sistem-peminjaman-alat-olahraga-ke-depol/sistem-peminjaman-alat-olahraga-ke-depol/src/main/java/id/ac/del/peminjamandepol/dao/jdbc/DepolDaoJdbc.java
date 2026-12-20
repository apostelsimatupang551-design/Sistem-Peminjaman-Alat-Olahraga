package id.ac.del.peminjamandepol.dao.jdbc;

import id.ac.del.peminjamandepol.dao.DepolDao;
import id.ac.del.peminjamandepol.exception.DataAksesException;
import id.ac.del.peminjamandepol.model.Depol;
import id.ac.del.peminjamandepol.util.KoneksiDatabase;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Objects;
import java.util.Optional;

/**
 * Implementasi DepolDao menggunakan JDBC PostgreSQL dengan PreparedStatement.
 */
public class DepolDaoJdbc implements DepolDao {

    private static final String SQL_FIND =
            "SELECT id_depol, nama_petugas, jabatan, kontak_depol FROM depol ORDER BY id_depol LIMIT 1";

    private final KoneksiDatabase koneksiDatabase;

    public DepolDaoJdbc(KoneksiDatabase koneksiDatabase) {
        this.koneksiDatabase = Objects.requireNonNull(koneksiDatabase, "koneksiDatabase wajib diisi");
    }

    @Override
    public Optional<Depol> find() {
        try (Connection conn = koneksiDatabase.getConnection();
                PreparedStatement ps = conn.prepareStatement(SQL_FIND);
                ResultSet rs = ps.executeQuery()) {
            if (!rs.next()) {
                return Optional.empty();
            }
            return Optional.of(new Depol(
                    rs.getString("id_depol"),
                    rs.getString("nama_petugas"),
                    rs.getString("jabatan"),
                    rs.getString("kontak_depol")));
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mengambil data Depol dari database.", e);
        }
    }
}
