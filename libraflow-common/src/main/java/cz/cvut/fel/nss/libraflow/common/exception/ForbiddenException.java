package cz.cvut.fel.nss.libraflow.common.exception;

/**
 * HTTP 403 - access denied (e.g. a MEMBER trying to return someone else's loan).
 */
public class ForbiddenException extends LibraFlowException {
    public ForbiddenException(String message) {
        super(message);
    }
}