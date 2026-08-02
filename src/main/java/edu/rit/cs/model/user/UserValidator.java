package edu.rit.cs.model.user;

import lombok.NonNull;

/**
 * Utility class for validating user data.
 *
 * @author Gavin Borne
 */
public class UserValidator {
  /**
   * Constructor to prevent instantiation.
   *
   * @throws IllegalStateException Always.
   */
  private UserValidator() throws IllegalStateException {
    throw new IllegalStateException("UserValidator is a utility class and cannot be instantiated.");
  }

  /**
   * Checks if the given username is a valid length (between 4 and 32).
   *
   * @param username The username to check.
   * @return True if the username is a valid length, false otherwise.
   */
  public static boolean usernameValidLength(@NonNull String username) {
    int length = username.length();
    return length >= 4 && length <= 32;
  }

  /**
   * Checks if the given username contains only valid characters (a-z, A-Z, 0-9, _).
   *
   * @param username The username to check.
   * @return True if the username contains only valid characters, false otherwise.
   */
  public static boolean usernameValidChars(@NonNull String username) {
    return username.matches("^[a-zA-Z0-9_]*$");
  }

  /**
   * Checks if the given first name is a valid length (between 1 and 20).
   *
   * @param firstName The first name to check.
   * @return True if the first name is a valid length, false otherwise.
   */
  public static boolean firstNameValidLength(@NonNull String firstName) {
    int length = firstName.length();
    return length >= 1 && length <= 20;
  }

  /**
   * Checks if the given first name contains only valid characters (a-z, A-Z).
   *
   * @param firstName The first name to check.
   * @return True if the first name contains only valid characters, false otherwise.
   */
  public static boolean firstNameValidChars(@NonNull String firstName) {
    return firstName.matches("^[a-zA-Z]*$");
  }

  /**
   * Checks if the given last name is a valid length (between 1 and 20).
   *
   * @param lastName The last name to check.
   * @return True if the last name is a valid length, false otherwise.
   */
  public static boolean lastNameValidLength(@NonNull String lastName) {
    int length = lastName.length();
    return length >= 1 && length <= 20;
  }

  /**
   * Checks if the given last name contains only valid characters (a-z, A-Z).
   *
   * @param lastName The last name to check.
   * @return True if the last name contains only valid characters, false otherwise.
   */
  public static boolean lastNameValidChars(@NonNull String lastName) {
    return lastName.matches("^[a-zA-Z]*$");
  }

  /**
   * Checks if the given email is valid.
   *
   * @param email The email to check.
   * @return True if the email is valid, false otherwise.
   */
  public static boolean emailValid(@NonNull String email) {
    return email.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");
  }

  /**
   * Checks if the given password is not empty or null.
   *
   * @param password The password to check.
   * @return True if the password is not empty or null, false otherwise.
   */
  public static boolean passwordIsNotEmpty(@NonNull String password) {
    return !password.isBlank();
  }

  /**
   * Checks if the given password is at least 8 characters long.
   *
   * @param password The password to check.
   * @return True if the password is at least 8 characters long, false otherwise.
   */
  public static boolean passwordIsAtLeast8Chars(@NonNull String password) {
    return password.length() >= 8;
  }

  /**
   * Checks if the given password contains at least one uppercase letter.
   *
   * @param password The password to check.
   * @return True if the password contains at least one uppercase letter, false otherwise.
   */
  public static boolean passwordContainsUppercase(@NonNull String password) {
    return password.matches(".*[A-Z].*");
  }

  /**
   * Checks if the given password contains at least one lowercase letter.
   *
   * @param password The password to check.
   * @return True if the password contains at least one lowercase letter, false otherwise.
   */
  public static boolean passwordContainsLowercase(@NonNull String password) {
    return password.matches(".*[a-z].*");
  }

  /**
   * Checks if the given password contains at least one digit.
   *
   * @param password The password to check.
   * @return True if the password contains at least one digit, false otherwise.
   */
  public static boolean passwordContainsDigit(@NonNull String password) {
    return password.matches(".*\\d.*");
  }

  /**
   * Checks if the given password contains at least one special character.
   *
   * @param password The password to check.
   * @return True if the password contains at least one special character, false otherwise.
   */
  public static boolean passwordContainsSpecialChar(@NonNull String password) {
    return password.matches(".*[^a-zA-Z0-9].*");
  }

  /**
   * Checks if the given password is valid.
   *
   * @param password The password to check.
   * @return True if the password is valid, false otherwise.
   */
  public static boolean passwordIsValid(@NonNull String password) {
    return passwordIsNotEmpty(password)
        && passwordIsAtLeast8Chars(password)
        && passwordContainsUppercase(password)
        && passwordContainsLowercase(password)
        && passwordContainsDigit(password)
        && passwordContainsSpecialChar(password);
  }

  @SuppressWarnings("checkstyle:NoFinalizer")
  @Override
  protected final void finalize() {}
}
