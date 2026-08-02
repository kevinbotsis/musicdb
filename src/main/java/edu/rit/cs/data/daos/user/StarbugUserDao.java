package edu.rit.cs.data.daos.user;

import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.user.User;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Optional;
import java.util.logging.Logger;
import lombok.NonNull;

/**
 * A user DAO using Starbug to access the database.
 *
 * @author Gavin Borne
 */
@SuppressFBWarnings(
    value = "EI_EXPOSE_REP2",
    justification =
        "Connection is an interface and cannot be defensively copied; "
            + "sharing the connection with the DAOs is intentional design.")
public final class StarbugUserDao implements UserDao {
  private static final @NonNull Logger LOGGER = Logger.getLogger(StarbugUserDao.class.getName());

  private final @NonNull Connection connection;

  /**
   * Creates a new StarbugUserDao.
   *
   * @param connection The Starbug connection to use.
   */
  public StarbugUserDao(@NonNull Connection connection) {
    this.connection = connection;
  }

  @Override
  public boolean registerUser(@NonNull User user, @NonNull String passwordHash)
      throws DatabaseErrorException {
    if (this.getUser(user.getUsername()).isPresent()) {
      return false;
    }

    String query =
        """
        insert into "user"
        values (?, ?, ?, ?, ?, ?, ?);
        """;
    try (PreparedStatement stmt = this.connection.prepareStatement(query)) {
      stmt.setString(1, user.getUsername());
      stmt.setString(2, user.getFirstName());
      stmt.setString(3, user.getLastName());
      stmt.setString(4, user.getEmail());
      stmt.setTimestamp(5, user.getCreationDate());
      stmt.setTimestamp(6, user.getLastAccess());
      stmt.setString(7, passwordHash);
      stmt.executeUpdate();
    } catch (SQLException e) {
      LOGGER.severe(e.getLocalizedMessage());
      throw new DatabaseErrorException("Error registering user: " + user.getUsername(), e);
    }

    return true;
  }

  @Override
  public @NonNull Optional<User> getUser(@NonNull String username) throws DatabaseErrorException {
    String query =
        """
        select username, firstname, lastname, email, creationdate, lastaccess
        from "user"
        where username = ?;
        """;
    try (PreparedStatement stmt = this.connection.prepareStatement(query)) {
      stmt.setString(1, username);
      ResultSet result = stmt.executeQuery();

      if (result.next()) {
        return Optional.of(
            new User(
                result.getString("username"),
                result.getString("firstname"),
                result.getString("lastname"),
                result.getString("email"),
                result.getTimestamp("creationdate"),
                result.getTimestamp("lastaccess")));
      } else {
        return Optional.empty();
      }
    } catch (SQLException e) {
      LOGGER.severe(e.getLocalizedMessage());
      throw new DatabaseErrorException("Error checking user: " + username, e);
    }
  }

  @Override
  public @NonNull Optional<String> getPasswordHash(@NonNull String username)
      throws DatabaseErrorException {
    String query =
        """
        select passwordhash
        from "user"
        where username = ?;
        """;
    try (PreparedStatement stmt = this.connection.prepareStatement(query)) {
      stmt.setString(1, username);
      ResultSet result = stmt.executeQuery();

      if (result.next()) {
        return Optional.of(result.getString("passwordhash"));
      } else {
        return Optional.empty();
      }
    } catch (SQLException e) {
      LOGGER.severe(e.getLocalizedMessage());
      throw new DatabaseErrorException("Error checking user: " + username, e);
    }
  }

  @Override
  public boolean updateLastAccess(@NonNull String username, @NonNull Timestamp lastAccess)
      throws DatabaseErrorException {
    String query =
        """
        update "user"
        set lastaccess = ?
        where username = ?;
        """;
    try (PreparedStatement stmt = this.connection.prepareStatement(query)) {
      stmt.setTimestamp(1, lastAccess);
      stmt.setString(2, username);
      return stmt.executeUpdate() == 1;
    } catch (SQLException e) {
      LOGGER.severe(e.getLocalizedMessage());
      throw new DatabaseErrorException("Error updating user: " + username, e);
    }
  }

  @Override
  public boolean emailTaken(@NonNull String email) throws DatabaseErrorException {
    String query =
        """
        select 1 -- no data needed
        from "user"
        where email = ?
        limit 1;
        """;
    try (PreparedStatement stmt = this.connection.prepareStatement(query)) {
      stmt.setString(1, email);
      try (ResultSet result = stmt.executeQuery()) {
        return result.next();
      }
    } catch (SQLException e) {
      LOGGER.severe(e.getLocalizedMessage());
      throw new DatabaseErrorException("Error checking email: " + email, e);
    }
  }
}
