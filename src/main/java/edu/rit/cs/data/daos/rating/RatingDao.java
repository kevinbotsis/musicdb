package edu.rit.cs.data.daos.rating;

import edu.rit.cs.errors.DatabaseErrorException;
import lombok.NonNull;

/**
 * DAO for rating songs.
 *
 * @author Jack Kraemer
 */
public interface RatingDao {

  /**
   * Records a user's rating for a specific song in the database.
   *
   * @param username The username of the user.
   * @param songId The ID of the song.
   * @param starRating The star rating.
   * @throws DatabaseErrorException If there is an error inserting the rating into the database.
   */
  void rateSong(@NonNull String username, int songId, int starRating) throws DatabaseErrorException;
}
