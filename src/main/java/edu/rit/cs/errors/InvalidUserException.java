package edu.rit.cs.errors;

/**
 * Thrown when a user contains invalid data.
 *
 * @author Gavin Borne
 */
public class InvalidUserException extends AppException {
  /**
   * Constructs a new InvalidUserException with the given message.
   *
   * @param message The error message.
   */
  public InvalidUserException(String message) {
    super(message);
  }
}
