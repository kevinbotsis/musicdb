package edu.rit.cs.data.daos.follow;

import edu.rit.cs.data.daos.user.UserDao;
import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.user.User;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;
import lombok.NonNull;

/**
 * A follow DAO using Starbug to access the database.
 *
 * @author Selene Shen
 * @author Gavin Borne
 * @author Kevin Botsis
 */
@SuppressFBWarnings(
    value = "EI_EXPOSE_REP2",
    justification =
        "Connection is an interface and cannot be defensively copied; "
            + "sharing the connection with the DAOs is intentional design.")
public final class StarbugFollowDao implements FollowDao {
  private static final @NonNull Logger LOGGER = Logger.getLogger(StarbugFollowDao.class.getName());

  private final @NonNull Connection connection;
  private final @NonNull UserDao userDao;

  /**
   * Creates a new StarbugFollowDao.
   *
   * @param connection The Starbug connection to use.
   * @param userDao The UserDao to use.
   */
  public StarbugFollowDao(@NonNull Connection connection, @NonNull UserDao userDao) {
    this.connection = connection;
    this.userDao = userDao;
  }

  @Override
  public boolean followUser(@NonNull String userFollowing, @NonNull String userFollowed)
      throws DatabaseErrorException {
    if (this.isFollowing(userFollowing, userFollowed)) {
      return false;
    }

    String query =
        """
        INSERT INTO follow (userfollowing, userfollowed)
        VALUES (?, ?);
        """;

    try (PreparedStatement stmt = this.connection.prepareStatement(query)) {
      stmt.setString(1, userFollowing);
      stmt.setString(2, userFollowed);
      stmt.executeUpdate();
      return true;
    } catch (SQLException e) {
      LOGGER.severe(e.getLocalizedMessage());
      throw new DatabaseErrorException(
          "Error creating follow: " + userFollowing + ", " + userFollowed, e);
    }
  }

  @Override
  public boolean unfollowUser(@NonNull String userFollowing, @NonNull String userFollowed)
      throws DatabaseErrorException {
    // check if follow exists first
    if (!this.isFollowing(userFollowing, userFollowed)) {
      return false;
    }

    String query =
        """
        DELETE FROM follow
        WHERE userfollowing = ? AND userfollowed = ?;
        """;

    try (PreparedStatement stmt = this.connection.prepareStatement(query)) {
      stmt.setString(1, userFollowing);
      stmt.setString(2, userFollowed);
      stmt.executeUpdate();
      return true;
    } catch (SQLException e) {
      LOGGER.severe(e.getLocalizedMessage());
      throw new DatabaseErrorException(
          "Error deleting follow: " + userFollowing + ", " + userFollowed, e);
    }
  }

  @Override
  public Optional<User> searchByEmail(@NonNull String email) throws DatabaseErrorException {
    String query =
        """
        select username, firstname, lastname, email, creationdate, lastaccess
        from "user"
        where email = ?;
        """;

    try (PreparedStatement stmt = this.connection.prepareStatement(query); ) {
      stmt.setString(1, email);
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
      throw new DatabaseErrorException("Error checking user email: " + email, e);
    }
  }

  @Override
  public List<String> listFollow(@NonNull String username) throws DatabaseErrorException {
    String query =
        """
        select userfollowed
        from follow
        where userfollowing = ?;
        """;

    ArrayList<String> followList = new ArrayList<>();

    try (PreparedStatement stmt = this.connection.prepareStatement(query); ) {
      stmt.setString(1, username);
      ResultSet result = stmt.executeQuery();

      while (result.next()) {
        followList.add(result.getString("userfollowed"));
      }
    } catch (SQLException e) {
      LOGGER.severe(e.getLocalizedMessage());
      throw new DatabaseErrorException("Error checking following users of: " + username, e);
    }
    return followList;
  }

  @Override
  public boolean isFollowing(@NonNull String userFollowing, @NonNull String userFollowed)
      throws DatabaseErrorException {
    String query =
        """
        select 1
        from follow
        where userfollowing = ? and userfollowed = ?
        limit 1;
        """;
    try (PreparedStatement stmt = this.connection.prepareStatement(query)) {
      stmt.setString(1, userFollowing);
      stmt.setString(2, userFollowed);
      try (ResultSet result = stmt.executeQuery()) {
        return result.next();
      }
    } catch (SQLException e) {
      LOGGER.severe(e.getLocalizedMessage());
      throw new DatabaseErrorException(
          "Error checking follow: " + userFollowing + ", " + userFollowed, e);
    }
  }

  /**
   * Gets the number of users following a given user.
   *
   * @param username username of the user who is being followed
   * @return Integer containing the number of followers.
   */
  @Override
  public @NonNull Integer numberFollowing(@NonNull String username) throws DatabaseErrorException {
    String query =
        """
        select count(userfollowing) as u
        from follow
        where userfollowed = ?;
        """;
    try (PreparedStatement stmt = this.connection.prepareStatement(query)) {
      stmt.setString(1, username);
      ResultSet result = stmt.executeQuery();

      if (result.next()) {
        return result.getInt("u");
      } else {
        return 0;
      }
    } catch (SQLException e) {
      LOGGER.severe(e.getLocalizedMessage());
      throw new DatabaseErrorException("Error counting followers following: " + username, e);
    }
  }

  /**
   * Gets the number of users being followed by a given user.
   *
   * @param username Username of the user who is following
   * @return Integer containing the number of users followed.
   */
  @Override
  public @NonNull Integer numberFollowed(@NonNull String username) throws DatabaseErrorException {
    String query =
        """
        select count(userfollowed) as u
        from follow
        where userfollowing = ?;
        """;
    try (PreparedStatement stmt = this.connection.prepareStatement(query)) {
      stmt.setString(1, username);
      ResultSet result = stmt.executeQuery();

      if (result.next()) {
        return result.getInt("u");
      } else {
        return 0;
      }
    } catch (SQLException e) {
      LOGGER.severe(e.getLocalizedMessage());
      throw new DatabaseErrorException("Error counting followers followed: " + username, e);
    }
  }
}
