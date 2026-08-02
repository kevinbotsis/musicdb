package edu.rit.cs.data.daos.user;

import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.user.User;
import java.sql.Timestamp;
import java.util.Optional;
import lombok.NonNull;

/**
 * DAO for users.
 *
 * @author Gavin Borne
 */
public interface UserDao {
  /**
   * Register a new user.
   *
   * @param user The user to register.
   * @param passwordHash The hashed password of the user.
   * @return True if the user was registered, false if the user already exists and thus could not be
   *     registered.
   * @throws DatabaseErrorException If there is an error writing to the database.
   */
  boolean registerUser(@NonNull User user, @NonNull String passwordHash)
      throws DatabaseErrorException;

  /**
   * Get the user with the given username.
   *
   * @param username The username of the user.
   * @return The user with the given username, or null if the user does not exist.
   * @throws DatabaseErrorException If there is an error reading from the database.
   */
  @NonNull
  Optional<User> getUser(@NonNull String username) throws DatabaseErrorException;

  /**
   * Get the password hash of the user with the given username.
   *
   * @param username The username of the user.
   * @return The password hash of the user with the given username, or null if the user does not
   *     exist.
   * @throws DatabaseErrorException If there is an error reading from the database.
   */
  @NonNull
  Optional<String> getPasswordHash(@NonNull String username) throws DatabaseErrorException;

  /**
   * Update the last access time of the user with the given username.
   *
   * @param username The username of the user.
   * @return True if the last access time was updated, false if the user does not exist or some
   *     other issue occurred when attempting to update the last access time.
   * @throws DatabaseErrorException If there is an error writing to the database.
   */
  boolean updateLastAccess(@NonNull String username, @NonNull Timestamp lastAccess)
      throws DatabaseErrorException;

  /**
   * Check if the email is already taken.
   *
   * @param email The email to check.
   * @return True if the email is already taken, false otherwise.
   * @throws DatabaseErrorException If there is an error reading from the database.
   */
  boolean emailTaken(@NonNull String email) throws DatabaseErrorException;
}
