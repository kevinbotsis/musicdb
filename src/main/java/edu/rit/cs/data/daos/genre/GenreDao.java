package edu.rit.cs.data.daos.genre;

import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.genre.Genre;
import java.util.Optional;
import lombok.NonNull;

/**
 * DAO for accessing genres.
 *
 * @author Ben Wingerter
 */
public interface GenreDao {
  /**
   * Retrieves a genre based on its unique identifier.
   *
   * @param genreId The id of the genre.
   * @return The genre, if it exists, otherwise null.
   * @throws DatabaseErrorException If there is a database error.
   */
  @NonNull
  Optional<Genre> getGenre(int genreId) throws DatabaseErrorException;

  /**
   * Retrieves a genre based on the song's unique identifier.
   *
   * @param songId The id of the song.
   * @return A genre if it exists, false otherwise.
   * @throws DatabaseErrorException If there is a database error.
   */
  @NonNull
  Optional<Genre> getGenreSong(int songId) throws DatabaseErrorException;
}
