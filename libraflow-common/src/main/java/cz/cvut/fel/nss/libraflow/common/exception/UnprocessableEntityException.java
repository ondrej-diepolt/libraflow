package cz.cvut.fel.nss.libraflow.common.exception;

/**
 * HTTP 422 – business rule violation (např. překročen limit 5 výpůjček,
 * uživatel má overdue výpůjčku a chce si půjčit další).
 */
public class UnprocessableEntityException extends LibraFlowException {
    public UnprocessableEntityException(String message) {
        super(message);
    }
}