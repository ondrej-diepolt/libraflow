package cz.cvut.fel.nss.libraflow.common.exception;

/**
 * HTTP 409 – konflikt stavu (např. duplicitní ISBN, username, email).
 */
public class ConflictException extends LibraFlowException {
    public ConflictException(String message) {
        super(message);
    }
}