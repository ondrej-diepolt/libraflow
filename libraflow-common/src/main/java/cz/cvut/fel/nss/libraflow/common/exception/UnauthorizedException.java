package cz.cvut.fel.nss.libraflow.common.exception;

/**
 * HTTP 401 – chybějící nebo neplatné credentials / JWT token.
 */
public class UnauthorizedException extends LibraFlowException {
    public UnauthorizedException(String message) {
        super(message);
    }
}