package edu.rit.cs.errors;

/**
 * Thrown when an email is already taken when a user tried to register with that email.
 *
 * @author Gavin Borne
 */
public class EmailAlreadyTakenException extends AppException {
  /**
   * Constructs a new EmailAlreadyTakenException with the given message.
   *
   * @param message The message to include in the exception.
   */
  public EmailAlreadyTakenException(String message) {
    super(message);
  }
}
