package cz.cvut.fel.nss.libraflow.common.exception;

/**
 * Base exception for all business errors in LibraFlow.
 */
public class LibraFlowException extends RuntimeException {
    public LibraFlowException(String message) {
        super(message);
    }

    public LibraFlowException(String message, Throwable cause) {
        super(message, cause);
    }
}