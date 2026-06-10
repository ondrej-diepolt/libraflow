package cz.cvut.fel.nss.libraflow.common.exception;

/**
 * HTTP 422 - business rule violation (e.g. the 5-loan limit exceeded, or the
 * user has an overdue loan and tries to borrow another).
 */
public class UnprocessableEntityException extends LibraFlowException {
    public UnprocessableEntityException(String message) {
        super(message);
    }
}