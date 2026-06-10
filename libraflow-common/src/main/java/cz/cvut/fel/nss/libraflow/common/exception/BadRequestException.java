package cz.cvut.fel.nss.libraflow.common.exception;

/**
 * HTTP 400 - malformed input, validation error.
 */
public class BadRequestException extends LibraFlowException {
    public BadRequestException(String message) {
        super(message);
    }
}