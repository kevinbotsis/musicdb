package edu.rit.cs.data.daos.songcollection;

import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.songcollection.SongCollection;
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
 * A song collection DAO using Starbug to access the database.
 *
 * <p>Provides methods for retrieving, creating, updating, and deleting song collections associated
 * with users.
 *
 * @author Kevin Botsis
 */
@SuppressFBWarnings(
    value = "EI_EXPOSE_REP2",
    justification =
        "Connection is an interface and cannot be defensively copied; "
            + "sharing the connection with the DAOs is intentional design.")
public final class StarbugSongCollectionDao implements SongCollectionDao {
  private static final @NonNull Logger LOGGER =
      Logger.getLogger(StarbugSongCollectionDao.class.getName());

  private final @NonNull Connection connection;

  /**
   * Creates a new StarbugSongCollectionDao.
   *
   * @param connection The Starbug connection to use.
   */
  public StarbugSongCollectionDao(@NonNull Connection connection) {
    this.connection = connection;
  }

  /**
   * Retrieves the names of all song collections owned by a user.
   *
   * @param username The username of the owner.
   * @return An array of song collection names.
   * @throws DatabaseErrorException If a database error occurs.
   */
  @Override
  public @NonNull List<String> getSongCollectionNames(@NonNull String username)
      throws DatabaseErrorException {
    String query =
        """
        select collectionname
        from songcollection
        where username = ?
        order by collectionname ASC;
        """;

    try (PreparedStatement stmt = this.connection.prepareStatement(query)) {
      stmt.setString(1, username);
      ResultSet result = stmt.executeQuery();

      List<String> collections = new ArrayList<>();
      while (result.next()) {
        collections.add(result.getString("collectionname"));
      }

      return collections;
    } catch (SQLException e) {
      LOGGER.severe(e.getLocalizedMessage());
      throw new DatabaseErrorException("Error getting song collections owned by: " + username, e);
    }
  }

  /**
   * Retrieves the number song collections owned by a user.
   *
   * @param username The username of the owner.
   * @return An integer for the number of song collections.
   * @throws DatabaseErrorException If a database error occurs.
   */
  @Override
  public @NonNull Integer getNumberSongCollection(@NonNull String username)
      throws DatabaseErrorException {
    String query =
        """
        select count(collectionname) as c
        from songcollection
        where username = ?;
        """;
    try (PreparedStatement stmt = this.connection.prepareStatement(query)) {
      stmt.setString(1, username);
      ResultSet result = stmt.executeQuery();

      if (result.next()) {
        return result.getInt("c");
      } else {
        return 0;
      }
    } catch (SQLException e) {
      LOGGER.severe(e.getLocalizedMessage());
      throw new DatabaseErrorException("Error checking finding songcollections by: " + username, e);
    }
  }

  /**
   * Retrieves a specific song collection by username and name.
   *
   * @param username The username of the owner.
   * @param name The name of the song collection.
   * @return An Optional containing the SongCollection if found, otherwise empty.
   * @throws DatabaseErrorException If a database error occurs.
   */
  @Override
  public @NonNull Optional<SongCollection> getSongCollection(
      @NonNull String username, @NonNull String name) throws DatabaseErrorException {

    String query =
        """
        select username, collectionname
        from songcollection
        where username = ? AND collectionname = ?;
        """;
    try (PreparedStatement stmt = this.connection.prepareStatement(query)) {
      stmt.setString(1, username);
      stmt.setString(2, name);
      ResultSet result = stmt.executeQuery();

      if (result.next()) {
        return Optional.of(
            new SongCollection(result.getString("username"), result.getString("collectionname")));
      } else {
        return Optional.empty();
      }
    } catch (SQLException e) {
      LOGGER.severe(e.getLocalizedMessage());
      throw new DatabaseErrorException("Error checking songcollection: " + name, e);
    }
  }

  /**
   * Creates a new song collection if it does not already exist.
   *
   * @param songCollection The SongCollection to create.
   * @return True if the collection was created, false if it already exists.
   * @throws DatabaseErrorException If a database error occurs.
   */
  @Override
  public boolean createSongCollection(@NonNull SongCollection songCollection)
      throws DatabaseErrorException {

    if (getSongCollection(songCollection.getUsername(), songCollection.getName()).isPresent()) {
      return false;
    }

    String query = "insert into songcollection values (?, ?)";
    try (PreparedStatement stmt = this.connection.prepareStatement(query)) {
      stmt.setString(1, songCollection.getUsername());
      stmt.setString(2, songCollection.getName());
      stmt.executeUpdate();
    } catch (SQLException e) {
      LOGGER.severe(e.getLocalizedMessage());
      throw new DatabaseErrorException(
          "Error creating Song Collection: " + songCollection.getName(), e);
    }

    return true;
  }

  /**
   * Updates the name of an existing song collection.
   *
   * @param songCollection The song collection with updated information.
   * @param name The current name of the song collection.
   * @return True if the update was successful, false otherwise.
   * @throws DatabaseErrorException If a database error occurs.
   */
  @Override
  public boolean updateSongCollectionName(
      @NonNull SongCollection songCollection, @NonNull String name) throws DatabaseErrorException {
    String query =
        "update songcollection set collectionname = ? where username = ? AND collectionname = ?;";
    try (PreparedStatement stmt = this.connection.prepareStatement(query)) {
      stmt.setString(1, name);
      stmt.setString(2, songCollection.getUsername());
      stmt.setString(3, songCollection.getName());
      return stmt.executeUpdate() == 1;
    } catch (SQLException e) {
      LOGGER.severe(e.getLocalizedMessage());
      throw new DatabaseErrorException(
          "Error updating songCollection: " + songCollection.getName(), e);
    }
  }

  /**
   * Deletes a song collection for a given user.
   *
   * @param username The username of the owner.
   * @param name The name of the song collection.
   * @return True if the collection was deleted, false if it does not exist.
   * @throws DatabaseErrorException If a database error occurs.
   */
  @Override
  public boolean deleteSongCollection(@NonNull String username, @NonNull String name)
      throws DatabaseErrorException {
    if (getSongCollection(username, name).isEmpty()) {
      return false;
    }

    String query = "delete from songcollection where username = ? and collectionname = ?;";
    try (PreparedStatement stmt = this.connection.prepareStatement(query)) {
      stmt.setString(1, username);
      stmt.setString(2, name);
      return stmt.executeUpdate() == 1;
    } catch (SQLException e) {
      LOGGER.severe(e.getLocalizedMessage());
      throw new DatabaseErrorException("Error deleting songCollection: " + name, e);
    }
  }
}
