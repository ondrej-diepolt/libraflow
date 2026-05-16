package cz.cvut.fel.nss.libraflow.common.exception;

/**
 * HTTP 403 – přístup zakázán (např. MEMBER se snaží vrátit cizí výpůjčku).
 */
public class ForbiddenException extends LibraFlowException {
    public ForbiddenException(String message) {
        super(message);
    }
}