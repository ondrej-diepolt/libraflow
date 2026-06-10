package cz.cvut.fel.nss.libraflow.common.exception;

/**
 * HTTP 401 - missing or invalid credentials / JWT token.
 */
public class UnauthorizedException extends LibraFlowException {
    public UnauthorizedException(String message) {
        super(message);
    }
}