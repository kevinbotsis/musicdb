package edu.rit.cs.errors;

/**
 * Thrown when an internal error occurs.
 *
 * @author Gavin Borne
 */
public class DatabaseErrorException extends AppException {
  /**
   * Constructs a new exception with the specified detail message.
   *
   * @param message The detail message.
   */
  public DatabaseErrorException(String message) {
    super(message);
  }

  /**
   * Constructs a new exception with the specified detail message.
   *
   * @param message The detail message.
   * @param cause The cause of the exception.
   */
  public DatabaseErrorException(String message, Throwable cause) {
    super(message, cause);
  }
}
