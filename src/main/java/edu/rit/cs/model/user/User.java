package edu.rit.cs.model.user;

import edu.rit.cs.data.daos.user.UserDao;
import edu.rit.cs.services.AuthService;
import java.sql.Timestamp;
import lombok.Getter;
import lombok.NonNull;
import lombok.ToString;

/**
 * An application view of a user of the musicdb application. This class does not store the user's
 * hashed password, but instead only the publicly facing data.
 *
 * @author Gavin Borne
 */
@ToString
public class User {
  private final @Getter @NonNull String username;
  private final @Getter @NonNull String firstName;
  private final @Getter @NonNull String lastName;
  private final @Getter @NonNull String email;
  private final @NonNull Timestamp creationDate;
  private final @NonNull Timestamp lastAccess;

  /**
   * Creates a new User. Only use this constructor directly if you want to manually build a user
   * from scratch, as this method does not perform and validity checks on the data passed in. The
   * recommended safe ways of accessing a user object are:
   *
   * <ul>
   *   <li>For authentication, using the {@link AuthService#register(String, String, String, String,
   *       String)} factory method.
   *   <li>For getting an existing user, using the {@link UserDao#getUser}() method.
   * </ul>
   *
   * @param username The username of the user.
   * @param firstName The first name of the user.
   * @param lastName The last name of the user.
   * @param email The email of the user.
   * @param creationDate The date the user was created.
   * @param lastAccess The last time the user was accessed.
   */
  public User(
      @NonNull String username,
      @NonNull String firstName,
      @NonNull String lastName,
      @NonNull String email,
      @NonNull Timestamp creationDate,
      @NonNull Timestamp lastAccess) {
    this.username = username;
    this.firstName = firstName;
    this.lastName = lastName;
    this.email = email;
    this.creationDate = new Timestamp(creationDate.getTime());
    this.lastAccess = new Timestamp(lastAccess.getTime());
  }

  /**
   * Returns a copy of the user's creation date.
   *
   * @return The date the user was created.
   */
  public @NonNull Timestamp getCreationDate() {
    return new Timestamp(creationDate.getTime());
  }

  /**
   * Returns a copy of the user's last access date.
   *
   * @return The last time the user was accessed.
   */
  public @NonNull Timestamp getLastAccess() {
    return new Timestamp(lastAccess.getTime());
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    User user = (User) o;
    return username.equals(user.username);
  }

  @Override
  public int hashCode() {
    return username.hashCode();
  }

  @SuppressWarnings("checkstyle:NoFinalizer")
  @Override
  protected final void finalize() {}
}
