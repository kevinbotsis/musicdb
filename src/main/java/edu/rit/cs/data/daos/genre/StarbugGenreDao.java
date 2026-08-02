package edu.rit.cs.data.daos.genre;

import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.genre.Genre;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import java.util.logging.Logger;
import lombok.NonNull;

/**
 * A genre DAO using Starbug to access the database.
 *
 * @author Ben Wingerter
 */
@SuppressFBWarnings(
    value = "EI_EXPOSE_REP2",
    justification =
        "Connection is an interface and cannot be defensively copied; "
            + "sharing the connection with the DAOs is intentional design.")
public final class StarbugGenreDao implements GenreDao {
  private static final @NonNull Logger LOGGER = Logger.getLogger(StarbugGenreDao.class.getName());

  private final @NonNull Connection connection;

  /**
   * Creates a new StarbugGenreDao.
   *
   * @param connection The Starbug connection to use.
   */
  public StarbugGenreDao(@NonNull Connection connection) {
    this.connection = connection;
  }

  @Override
  public @NonNull Optional<Genre> getGenre(int genreId) throws DatabaseErrorException {
    String query =
        """
        select genreid, genrename
        from genre
        where genreid=?
        """;
    try (PreparedStatement stmt = this.connection.prepareStatement(query)) {
      stmt.setInt(1, genreId);
      ResultSet result = stmt.executeQuery();
      if (result.next()) {
        return Optional.of(new Genre(result.getInt("genreid"), result.getString("genrename")));
      } else {
        return Optional.empty();
      }
    } catch (SQLException e) {
      LOGGER.severe(e.getLocalizedMessage());
      throw new DatabaseErrorException("Error getting genre: " + genreId, e);
    }
  }

  @Override
  public @NonNull Optional<Genre> getGenreSong(int songId) throws DatabaseErrorException {
    String query =
        """
        SELECT g.genreid, g.genrename
        FROM genre g
        JOIN songgenre sg ON g.genreid=sg.genreid
        WHERE sg.songid = ?
        """;
    try (PreparedStatement stmt = this.connection.prepareStatement(query)) {
      stmt.setInt(1, songId);
      try (ResultSet result = stmt.executeQuery()) {
        if (result.next()) {
          return Optional.of(new Genre(result.getInt("genreid"), result.getString("genrename")));
        } else {
          return Optional.empty();
        }
      }
    } catch (SQLException e) {
      LOGGER.severe(e.getLocalizedMessage());
      throw new DatabaseErrorException("Error getting genre from song: " + songId, e);
    }
  }
}
