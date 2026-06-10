package cz.cvut.fel.nss.libraflow.common.exception;

/**
 * HTTP 409 - state conflict (e.g. duplicate ISBN, username, email).
 */
public class ConflictException extends LibraFlowException {
    public ConflictException(String message) {
        super(message);
    }
}