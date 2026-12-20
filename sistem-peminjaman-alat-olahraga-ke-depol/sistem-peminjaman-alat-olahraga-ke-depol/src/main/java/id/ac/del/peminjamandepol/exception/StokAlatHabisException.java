package id.ac.del.peminjamandepol.exception;

/**
 * Dilempar ketika stok alat olahraga tidak mencukupi jumlah permintaan peminjaman.
 */
public class StokAlatHabisException extends RuntimeException {

    public StokAlatHabisException(String message) {
        super(message);
    }

    public StokAlatHabisException(String message, Throwable cause) {
        super(message, cause);
    }
}
