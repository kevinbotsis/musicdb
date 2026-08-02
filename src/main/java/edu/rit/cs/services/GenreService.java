package edu.rit.cs.services;

import edu.rit.cs.data.daos.genre.GenreDao;
import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.genre.Genre;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.Optional;
import lombok.NonNull;

/**
 * Service layer for genre-related operations.
 *
 * @author Gavin Borne
 */
public class GenreService extends AppService {
  private final @NonNull GenreDao genreDao;

  /**
   * Creates a new GenreService.
   *
   * @param genreDao The DAO for genre operations.
   */
  @SuppressFBWarnings(
      value = "EI_EXPOSE_REP2",
      justification = "False positive - interfaces cannot be copied")
  public GenreService(@NonNull GenreDao genreDao) {
    this.genreDao = genreDao;
  }

  /**
   * Get a genre by its ID.
   *
   * @param genreId The ID of the genre.
   * @return The genre if found, otherwise empty.
   * @throws DatabaseErrorException If there is a database error.
   */
  public @NonNull Optional<Genre> getGenre(int genreId) throws DatabaseErrorException {
    return genreDao.getGenre(genreId);
  }

  /**
   * Get the genre of a song by its ID.
   *
   * @param songId The ID of the song.
   * @return The genre of the song if found, otherwise empty.
   * @throws DatabaseErrorException If there is a database error.
   */
  public @NonNull Optional<Genre> getGenreSong(int songId) throws DatabaseErrorException {
    return genreDao.getGenreSong(songId);
  }
}
