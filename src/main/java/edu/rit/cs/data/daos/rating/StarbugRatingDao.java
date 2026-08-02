package edu.rit.cs.data.daos.rating;

import edu.rit.cs.errors.DatabaseErrorException;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.logging.Logger;
import lombok.NonNull;

/**
 * A DAO for managing song ratings in the Starbug database.
 *
 * @author Jack Kraemer
 */
@SuppressFBWarnings(
    value = "EI_EXPOSE_REP2",
    justification =
        "Connection is an interface and cannot be defensively copied; "
            + "sharing the connection with the DAOs is intentional design.")
public final class StarbugRatingDao implements RatingDao {
  private static final @NonNull Logger LOGGER = Logger.getLogger(StarbugRatingDao.class.getName());

  private final @NonNull Connection connection;

  /**
   * Constructs a new StarbugRatingDao with the given database connection.
   *
   * @param connection The connection to the database.
   */
  public StarbugRatingDao(@NonNull Connection connection) {
    this.connection = connection;
  }

  @Override
  public void rateSong(@NonNull String username, int songId, int starRating)
      throws DatabaseErrorException {
    String query =
        """
        INSERT INTO ratesong
        VALUES (?, ?, ?)
        ON CONFLICT (username, songid) DO UPDATE
        SET rating = EXCLUDED.rating
        """;
    try (PreparedStatement stmt = this.connection.prepareStatement(query)) {
      stmt.setString(1, username);
      stmt.setInt(2, songId);
      stmt.setInt(3, starRating);
      stmt.executeUpdate();
    } catch (SQLException e) {
      LOGGER.severe(e.getLocalizedMessage());
      throw new DatabaseErrorException("Error creating rating: " + username + ", " + songId, e);
    }
  }
}
