package id.ac.del.peminjamandepol.exception;

/**
 * Dilempar ketika pihak yang mencoba melakukan approval, penolakan, atau verifikasi
 * pengembalian bukan entitas Depol yang sah.
 */
public class AksesApprovalException extends RuntimeException {

    public AksesApprovalException(String message) {
        super(message);
    }

    public AksesApprovalException(String message, Throwable cause) {
        super(message, cause);
    }
}
