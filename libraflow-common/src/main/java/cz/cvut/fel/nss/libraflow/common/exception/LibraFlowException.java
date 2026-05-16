package cz.cvut.fel.nss.libraflow.common.exception;

/**
 * Základní výjimka pro všechny business chyby v LibraFlow.
 */
public class LibraFlowException extends RuntimeException {
  public LibraFlowException(String message) {
    super(message);
  }

  public LibraFlowException(String message, Throwable cause) {
    super(message, cause);
  }
}