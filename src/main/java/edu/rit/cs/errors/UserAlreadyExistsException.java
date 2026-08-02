package edu.rit.cs.errors;

/**
 * Thrown when a user already exists in a scenario where a user is expected not to exist.
 *
 * @author Gavin Borne
 */
public class UserAlreadyExistsException extends AppException {
  /**
   * Constructs a new UserAlreadyExistsException with the given message.
   *
   * @param message The message to include in the exception.
   */
  public UserAlreadyExistsException(String message) {
    super(message);
  }
}
