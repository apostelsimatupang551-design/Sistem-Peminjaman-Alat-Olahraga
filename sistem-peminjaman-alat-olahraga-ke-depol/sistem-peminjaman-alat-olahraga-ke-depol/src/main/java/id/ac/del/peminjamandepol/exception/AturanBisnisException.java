package id.ac.del.peminjamandepol.exception;

/**
 * Dilempar ketika input atau transisi status melanggar aturan bisnis
 * (misalnya jumlah <= 0, melebihi batas unit/hari, atau status transaksi tidak valid).
 */
public class AturanBisnisException extends RuntimeException {

    public AturanBisnisException(String message) {
        super(message);
    }

    public AturanBisnisException(String message, Throwable cause) {
        super(message, cause);
    }
}
