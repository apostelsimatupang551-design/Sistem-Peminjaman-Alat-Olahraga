package id.ac.del.peminjamandepol.dao.jdbc;

import id.ac.del.peminjamandepol.dao.PeminjamanDao;
import id.ac.del.peminjamandepol.exception.DataAksesException;
import id.ac.del.peminjamandepol.exception.DataTidakDitemukanException;
import id.ac.del.peminjamandepol.model.Peminjaman;
import id.ac.del.peminjamandepol.model.StatusPeminjaman;
import id.ac.del.peminjamandepol.util.KoneksiDatabase;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Implementasi PeminjamanDao menggunakan JDBC PostgreSQL dengan PreparedStatement
 * dan transaksi eksplisit (setAutoCommit, commit, rollback) saat memperbarui status dan stok.
 */
public class PeminjamanDaoJdbc implements PeminjamanDao {

    private static final String BASE_SELECT =
            "SELECT id_peminjaman, nim, kode_alat, id_depol, jumlah, tanggal_pinjam, tanggal_kembali, status "
                    + "FROM peminjaman";
    private static final String SQL_FIND_BY_ID = BASE_SELECT + " WHERE id_peminjaman = ?";
    private static final String SQL_FIND_ALL = BASE_SELECT + " ORDER BY tanggal_pinjam DESC, id_peminjaman";
    private static final String SQL_FIND_BY_NIM =
            BASE_SELECT + " WHERE nim = ? ORDER BY tanggal_pinjam DESC, id_peminjaman";
    private static final String SQL_FIND_BY_STATUS =
            BASE_SELECT + " WHERE status = ? ORDER BY tanggal_pinjam DESC, id_peminjaman";
    private static final String SQL_INSERT =
            "INSERT INTO peminjaman (id_peminjaman, nim, kode_alat, id_depol, jumlah, "
                    + "tanggal_pinjam, tanggal_kembali, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_UPDATE_STATUS =
            "UPDATE peminjaman SET status = ? WHERE id_peminjaman = ?";
    private static final String SQL_UPDATE_STOK =
            "UPDATE alat_olahraga SET stok_tersedia = ? WHERE kode_alat = ?";

    private final KoneksiDatabase koneksiDatabase;

    public PeminjamanDaoJdbc(KoneksiDatabase koneksiDatabase) {
        this.koneksiDatabase = Objects.requireNonNull(koneksiDatabase, "koneksiDatabase wajib diisi");
    }

    @Override
    public Optional<Peminjaman> findById(String idPeminjaman) {
        try (Connection conn = koneksiDatabase.getConnection();
                PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_ID)) {
            ps.setString(1, idPeminjaman);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAksesException(
                    "Gagal mencari transaksi peminjaman " + idPeminjaman + ".", e);
        }
    }

    @Override
    public List<Peminjaman> findAll() {
        return queryList(SQL_FIND_ALL, null, "Gagal mengambil daftar peminjaman.");
    }

    @Override
    public List<Peminjaman> findByNim(String nim) {
        return queryList(SQL_FIND_BY_NIM, nim, "Gagal mengambil peminjaman mahasiswa " + nim + ".");
    }

    @Override
    public List<Peminjaman> findByStatus(StatusPeminjaman status) {
        return queryList(
                SQL_FIND_BY_STATUS,
                status.name(),
                "Gagal mengambil peminjaman berdasarkan status " + status + ".");
    }

    @Override
    public void save(Peminjaman peminjaman) {
        try (Connection conn = koneksiDatabase.getConnection();
                PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {
            ps.setString(1, peminjaman.getIdPeminjaman());
            ps.setString(2, peminjaman.getNim());
            ps.setString(3, peminjaman.getKodeAlat());
            ps.setString(4, peminjaman.getIdDepol());
            ps.setInt(5, peminjaman.getJumlah());
            ps.setDate(6, Date.valueOf(peminjaman.getTanggalPinjam()));
            ps.setDate(7, Date.valueOf(peminjaman.getTanggalKembali()));
            ps.setString(8, peminjaman.getStatus().name());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException(
                    "Gagal menyimpan transaksi peminjaman " + peminjaman.getIdPeminjaman() + ".", e);
        }
    }

    @Override
    public void updateStatus(String idPeminjaman, StatusPeminjaman statusBaru) {
        try (Connection conn = koneksiDatabase.getConnection();
                PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_STATUS)) {
            ps.setString(1, statusBaru.name());
            ps.setString(2, idPeminjaman);
            int updated = ps.executeUpdate();
            if (updated == 0) {
                throw new DataTidakDitemukanException(
                        "Transaksi peminjaman " + idPeminjaman + " tidak ditemukan.");
            }
        } catch (SQLException e) {
            throw new DataAksesException(
                    "Gagal memperbarui status peminjaman " + idPeminjaman + ".", e);
        }
    }

    @Override
    public void updateStatusDanStok(
            String idPeminjaman,
            StatusPeminjaman statusBaru,
            String kodeAlat,
            int stokBaru) {
        try (Connection conn = koneksiDatabase.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psStatus = conn.prepareStatement(SQL_UPDATE_STATUS);
                    PreparedStatement psStok = conn.prepareStatement(SQL_UPDATE_STOK)) {
                psStatus.setString(1, statusBaru.name());
                psStatus.setString(2, idPeminjaman);
                int statusUpdated = psStatus.executeUpdate();

                psStok.setInt(1, stokBaru);
                psStok.setString(2, kodeAlat);
                int stokUpdated = psStok.executeUpdate();

                if (statusUpdated == 0 || stokUpdated == 0) {
                    conn.rollback();
                    throw new DataTidakDitemukanException(
                            "Transaksi atau alat olahraga tidak ditemukan saat pembaruan atomik.");
                }
                conn.commit();
            } catch (SQLException | RuntimeException ex) {
                rollbackQuietly(conn, ex);
                if (ex instanceof DataTidakDitemukanException notFound) {
                    throw notFound;
                }
                throw new DataAksesException(
                        "Transaksi gagal saat memperbarui status peminjaman dan stok alat.", ex);
            } finally {
                resetAutoCommitQuietly(conn);
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mengelola koneksi transaksi database.", e);
        }
    }

    private List<Peminjaman> queryList(String sql, String parameter, String errorMessage) {
        List<Peminjaman> hasil = new ArrayList<>();
        try (Connection conn = koneksiDatabase.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            if (parameter != null) {
                ps.setString(1, parameter);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(mapRow(rs));
                }
            }
            return hasil;
        } catch (SQLException e) {
            throw new DataAksesException(errorMessage, e);
        }
    }

    private void rollbackQuietly(Connection conn, Exception original) {
        try {
            conn.rollback();
        } catch (SQLException rollbackEx) {
            original.addSuppressed(rollbackEx);
        }
    }

    private void resetAutoCommitQuietly(Connection conn) {
        try {
            conn.setAutoCommit(true);
        } catch (SQLException ignored) {
            // Koneksi segera ditutup oleh try-with-resources.
        }
    }

    private Peminjaman mapRow(ResultSet rs) throws SQLException {
        return new Peminjaman(
                rs.getString("id_peminjaman"),
                rs.getString("nim"),
                rs.getString("kode_alat"),
                rs.getString("id_depol"),
                rs.getInt("jumlah"),
                rs.getDate("tanggal_pinjam").toLocalDate(),
                rs.getDate("tanggal_kembali").toLocalDate(),
                StatusPeminjaman.valueOf(rs.getString("status")));
    }
}
