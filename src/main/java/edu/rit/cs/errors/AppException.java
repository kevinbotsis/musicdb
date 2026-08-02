package edu.rit.cs.errors;

/**
 * An exception thrown when an error occurs in the application.
 *
 * @author Gavin Borne
 */
abstract class AppException extends Exception {
  /**
   * Construct a new AppException.
   *
   * @param message The error message.
   */
  protected AppException(String message) {
    super(message);
  }

  /**
   * Construct a new AppException.
   *
   * @param message The error message.
   * @param cause The cause of the error.
   */
  protected AppException(String message, Throwable cause) {
    super(message, cause);
  }

  /** Seals finalization to prevent finalizer attacks on partially-constructed instances. */
  @SuppressWarnings("checkstyle:NoFinalizer")
  @Override
  protected final void finalize() {}
}
