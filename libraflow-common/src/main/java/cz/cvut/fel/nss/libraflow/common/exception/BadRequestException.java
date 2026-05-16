package cz.cvut.fel.nss.libraflow.common.exception;

/**
 * HTTP 400 – chybný vstupní formát, validační chyba.
 */
public class BadRequestException extends LibraFlowException {
    public BadRequestException(String message) {
        super(message);
    }
}