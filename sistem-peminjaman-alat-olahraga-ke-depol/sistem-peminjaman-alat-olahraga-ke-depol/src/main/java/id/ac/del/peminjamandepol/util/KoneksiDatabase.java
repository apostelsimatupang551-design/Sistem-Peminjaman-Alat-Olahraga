package id.ac.del.peminjamandepol.util;

import id.ac.del.peminjamandepol.exception.DataAksesException;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Satu-satunya penyedia koneksi JDBC PostgreSQL yang membaca konfigurasi dari db.properties.
 */
public final class KoneksiDatabase {

    private static final String DEFAULT_PROPERTIES = "db.properties";

    private final String url;
    private final String user;
    private final String password;

    public KoneksiDatabase() {
        this(DEFAULT_PROPERTIES);
    }

    public KoneksiDatabase(String resourceName) {
        Properties props = loadProperties(resourceName);
        this.url = requireProperty(props, "db.url");
        this.user = requireProperty(props, "db.user");
        this.password = requireProperty(props, "db.password");
        String driver = props.getProperty("db.driver", "org.postgresql.Driver");
        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            throw new DataAksesException("Driver JDBC tidak ditemukan: " + driver, e);
        }
    }

    public Connection getConnection() {
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw new DataAksesException("Gagal membuka koneksi ke database PostgreSQL.", e);
        }
    }

    private Properties loadProperties(String resourceName) {
        Properties props = new Properties();
        try (InputStream input = KoneksiDatabase.class.getClassLoader().getResourceAsStream(resourceName)) {
            if (input == null) {
                throw new DataAksesException("File konfigurasi database tidak ditemukan: " + resourceName);
            }
            props.load(input);
            return props;
        } catch (IOException e) {
            throw new DataAksesException("Gagal membaca konfigurasi database: " + resourceName, e);
        }
    }

    private String requireProperty(Properties props, String key) {
        String value = props.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new DataAksesException("Properti database '" + key + "' belum dikonfigurasi.");
        }
        return value.trim();
    }
}
