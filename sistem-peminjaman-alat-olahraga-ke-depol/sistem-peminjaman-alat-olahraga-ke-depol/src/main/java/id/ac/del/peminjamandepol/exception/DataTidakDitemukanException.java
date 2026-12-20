package id.ac.del.peminjamandepol.exception;

/**
 * Dilempar ketika data Mahasiswa, AlatOlahraga, Depol, atau Peminjaman
 * tidak ditemukan di penyimpanan data.
 */
public class DataTidakDitemukanException extends RuntimeException {

    public DataTidakDitemukanException(String message) {
        super(message);
    }

    public DataTidakDitemukanException(String message, Throwable cause) {
        super(message, cause);
    }
}
