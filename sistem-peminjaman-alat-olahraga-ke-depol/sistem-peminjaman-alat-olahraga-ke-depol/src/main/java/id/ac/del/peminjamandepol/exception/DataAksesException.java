package id.ac.del.peminjamandepol.exception;

/**
 * Membungkus SQLException pada lapisan dao/jdbc agar detail java.sql
 * tidak bocor ke lapisan Service, Controller, maupun View.
 */
public class DataAksesException extends RuntimeException {

    public DataAksesException(String message) {
        super(message);
    }

    public DataAksesException(String message, Throwable cause) {
        super(message, cause);
    }
}
