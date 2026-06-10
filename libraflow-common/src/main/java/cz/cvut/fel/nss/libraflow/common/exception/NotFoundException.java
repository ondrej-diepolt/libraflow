package cz.cvut.fel.nss.libraflow.common.exception;

/**
 * HTTP 404 - entity not found.
 */
public class NotFoundException extends LibraFlowException {
    public NotFoundException(String message) {
        super(message);
    }

    /**
     * Factory method for consistent message formatting.
     */
    public static NotFoundException of(String entity, Object id) {
        return new NotFoundException(entity + " with id " + id + " not found");
    }
}