package edu.rit.cs.services;

import edu.rit.cs.data.daos.user.UserDao;
import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.errors.EmailAlreadyTakenException;
import edu.rit.cs.errors.InvalidUserException;
import edu.rit.cs.errors.UserAlreadyExistsException;
import edu.rit.cs.model.user.User;
import edu.rit.cs.model.user.UserValidator;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.sql.Timestamp;
import java.util.Optional;
import lombok.NonNull;

/**
 * Authentication service for user login/registration.
 *
 * @author Gavin Borne
 */
public class AuthService extends AppService {
  private final @NonNull UserDao userDao;

  /**
   * Construct an AuthService with a UserDao.
   *
   * @param userDao The {@link UserDao} to use.
   */
  @SuppressFBWarnings(
      value = "EI_EXPOSE_REP2",
      justification = "False positive - interfaces cannot be copied")
  public AuthService(@NonNull UserDao userDao) {
    this.userDao = userDao;
  }

  /**
   * Register a new user.
   *
   * @param username The username of the user.
   * @param password The password of the user.
   * @param firstName The first name of the user.
   * @param lastName The last name of the user.
   * @param email The email of the user.
   * @return The registered user.
   * @throws InvalidUserException Thrown if the user contains invalid data.
   * @throws DatabaseErrorException Thrown if there is a database error.
   * @throws UserAlreadyExistsException Thrown if the user already exists.
   * @throws EmailAlreadyTakenException Thrown if the email is already taken.
   */
  public @NonNull User register(
      @NonNull String username,
      @NonNull String password,
      @NonNull String firstName,
      @NonNull String lastName,
      @NonNull String email)
      throws InvalidUserException,
          DatabaseErrorException,
          UserAlreadyExistsException,
          EmailAlreadyTakenException {
    Optional<InvalidUserException> maybeError =
        verifyUser(username, password, firstName, lastName, email);
    if (maybeError.isPresent()) {
      throw maybeError.get();
    }

    Optional<User> existing = this.userDao.getUser(username);

    if (existing.isPresent()) {
      throw new UserAlreadyExistsException("A user with this username already exists.");
    }

    if (this.userDao.emailTaken(email)) {
      throw new EmailAlreadyTakenException("Email already taken.");
    }

    String hashedPassword = PasswordService.hash(password);
    Timestamp now = new Timestamp(System.currentTimeMillis());

    User user = new User(username, firstName, lastName, email, now, now);
    boolean success = this.userDao.registerUser(user, hashedPassword);
    if (!success) {
      throw new UserAlreadyExistsException("A user with this username already exists.");
    }
    return user;
  }

  /**
   * Attempt to login a user. Returns true if the login was successful, false otherwise. A login
   * will fail if:
   *
   * <ul>
   *   <li>The user does not exist.
   *   <li>The password cannot be found.
   *   <li>The password is incorrect.
   *   <li>A database error occurs.
   * </ul>
   *
   * <p>A login will only succeed if this method fully runs through all checks, reads, and writes,
   * and returns true.
   *
   * @param username The username of the user.
   * @param password The password of the user.
   * @return The logged in user.
   * @throws InvalidUserException If credentials are wrong or the user does not exist.
   * @throws DatabaseErrorException If a database error occurs.
   */
  public @NonNull User login(@NonNull String username, @NonNull String password)
      throws InvalidUserException, DatabaseErrorException {
    Optional<String> maybeHashedPassword = this.userDao.getPasswordHash(username);
    if (maybeHashedPassword.isEmpty()) {
      throw new InvalidUserException("Invalid username or password.");
    }

    if (!PasswordService.verify(password, maybeHashedPassword.get())) {
      throw new InvalidUserException("Invalid username or password.");
    }

    Timestamp now = new Timestamp(System.currentTimeMillis());
    this.userDao.updateLastAccess(username, now);

    // getUser is safe to call here, we already confirmed the user exists
    return this.userDao
        .getUser(username)
        .orElseThrow(() -> new DatabaseErrorException("User vanished after login: " + username));
  }

  private @NonNull Optional<InvalidUserException> verifyUser(
      @NonNull String username,
      @NonNull String password,
      @NonNull String firstName,
      @NonNull String lastName,
      @NonNull String email) {
    if (!UserValidator.usernameValidLength(username)) {
      return Optional.of(new InvalidUserException("Username must be between 4 and 32 characters."));
    }
    if (!UserValidator.usernameValidChars(username)) {
      return Optional.of(
          new InvalidUserException("A username can only contain characters a-z, A-Z, 0-9, and _."));
    }
    if (!UserValidator.firstNameValidLength(firstName)) {
      return Optional.of(
          new InvalidUserException("A first name must be between 1 and 20 characters."));
    }
    if (!UserValidator.firstNameValidChars(firstName)) {
      return Optional.of(
          new InvalidUserException("A first name can only contain characters a-z and A-Z."));
    }
    if (!UserValidator.lastNameValidLength(lastName)) {
      return Optional.of(
          new InvalidUserException("A last name must be between 1 and 20 characters."));
    }
    if (!UserValidator.lastNameValidChars(lastName)) {
      return Optional.of(
          new InvalidUserException("A last name can only contain characters a-z and A-Z."));
    }
    if (!UserValidator.emailValid(email)) {
      return Optional.of(new InvalidUserException("A valid email is required."));
    }
    if (!UserValidator.passwordIsNotEmpty(password)) {
      return Optional.of(new InvalidUserException("A non-empty password is required."));
    }
    if (!UserValidator.passwordIsAtLeast8Chars(password)) {
      return Optional.of(
          new InvalidUserException("A password must be at least 8 characters long."));
    }
    if (!UserValidator.passwordContainsLowercase(password)) {
      return Optional.of(
          new InvalidUserException("A password must contain at least one lowercase letter."));
    }
    if (!UserValidator.passwordContainsUppercase(password)) {
      return Optional.of(
          new InvalidUserException("A password must contain at least one uppercase letter."));
    }
    if (!UserValidator.passwordContainsDigit(password)) {
      return Optional.of(new InvalidUserException("A password must contain at least one digit."));
    }
    if (!UserValidator.passwordContainsSpecialChar(password)) {
      return Optional.of(
          new InvalidUserException("A password must contain at least one special character."));
    }

    return Optional.empty();
  }
}
