package edu.rit.cs.data.daos.album;

import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.album.Album;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import java.util.logging.Logger;
import lombok.NonNull;

/**
 * A album DAO using Starbug to access the database.
 *
 * @author Ben Wingerter
 */
@SuppressFBWarnings(
    value = "EI_EXPOSE_REP2",
    justification =
        "Connection is an interface and cannot be defensively copied; "
            + "sharing the connection with the DAOs is intentional design.")
public final class StarbugAlbumDao implements AlbumDao {
  private static final @NonNull Logger LOGGER = Logger.getLogger(StarbugAlbumDao.class.getName());

  private final @NonNull Connection connection;

  /**
   * Creates a new StarbugAlbumDao.
   *
   * @param connection The Starbug connection to use.
   */
  public StarbugAlbumDao(@NonNull Connection connection) {
    this.connection = connection;
  }

  @Override
  public @NonNull Optional<Album> getAlbum(int albumId) throws DatabaseErrorException {
    String query =
        """
        select albumid, albumname, albumreleasedate
        from album
        where albumid=?;
        """;
    try (PreparedStatement stmt = this.connection.prepareStatement(query)) {
      stmt.setInt(1, albumId);
      ResultSet result = stmt.executeQuery();
      if (result.next()) {
        return Optional.of(
            new Album(
                result.getInt("albumid"),
                result.getString("albumname"),
                result.getTimestamp("albumreleasedate")));
      } else {
        return Optional.empty();
      }
    } catch (SQLException e) {
      LOGGER.severe(e.getLocalizedMessage());
      throw new DatabaseErrorException("Error checking album: " + albumId, e);
    }
  }
}
