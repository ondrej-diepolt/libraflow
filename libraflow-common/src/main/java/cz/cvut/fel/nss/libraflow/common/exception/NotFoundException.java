package cz.cvut.fel.nss.libraflow.common.exception;

/**
 * HTTP 404 – entita nenalezena.
 */
public class NotFoundException extends LibraFlowException {
    public NotFoundException(String message) {
        super(message);
    }

    /**
     * Factory metoda pro konzistentní formátování zpráv.
     */
    public static NotFoundException of(String entity, Object id) {
        return new NotFoundException(entity + " with id " + id + " not found");
    }
}