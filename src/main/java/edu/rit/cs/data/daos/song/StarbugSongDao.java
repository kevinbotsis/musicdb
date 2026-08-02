package edu.rit.cs.data.daos.song;

import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.song.Song;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import java.util.logging.Logger;
import lombok.NonNull;

/**
 * A song DAO using Starbug to access the database.
 *
 * @author Jack Kraemer
 */
@SuppressFBWarnings(
    value = "EI_EXPOSE_REP2",
    justification =
        "Connection is an interface and cannot be defensively copied; "
            + "sharing the connection with the DAOs is intentional design.")
public final class StarbugSongDao implements SongDao {
  private static final @NonNull Logger LOGGER = Logger.getLogger(StarbugSongDao.class.getName());

  private final @NonNull Connection connection;

  /**
   * Creates a new StarbugSongDao.
   *
   * @param connection The Starbug connection to use.
   */
  public StarbugSongDao(@NonNull Connection connection) {
    this.connection = connection;
  }

  @Override
  public @NonNull Optional<Song> getSong(int songId) throws DatabaseErrorException {
    String query =
        """
        select songid, songtitle, songreleasedate, length
        from song
        where songid=?
        """;
    try (PreparedStatement stmt = this.connection.prepareStatement(query)) {
      stmt.setInt(1, songId);
      ResultSet result = stmt.executeQuery();
      if (result.next()) {
        return Optional.of(
            new Song(
                result.getInt("songid"),
                result.getString("songtitle"),
                result.getTimestamp("songreleasedate"),
                result.getInt("length")));
      } else {
        return Optional.empty();
      }
    } catch (SQLException e) {
      LOGGER.severe(e.getLocalizedMessage());
      throw new DatabaseErrorException("Error checking song: " + songId, e);
    }
  }
}
