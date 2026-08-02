package edu.rit.cs.data.daos.song;

import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.song.Song;
import java.util.Optional;
import lombok.NonNull;

/**
 * Data Access Object interface for Song entities.
 *
 * <p>Provides methods to interact with the song data layer, handling persistence and retrieval
 * operations.
 *
 * @author Jack Kraemer
 */
public interface SongDao {
  /**
   * Retrieves a song by its unique identifier.
   *
   * @param songId The ID of the song to get.
   * @return The song, if it exists. Otherwise, null.
   * @throws DatabaseErrorException If there is an issue reading from the database.
   */
  @NonNull
  Optional<Song> getSong(int songId) throws DatabaseErrorException;
}
