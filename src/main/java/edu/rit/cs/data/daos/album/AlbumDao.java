package edu.rit.cs.data.daos.album;

import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.album.Album;
import java.util.Optional;
import lombok.NonNull;

/**
 * DAO for albums.
 *
 * @author Ben Wingerter
 */
public interface AlbumDao {

  /**
   * Get the album with the given albumId.
   *
   * @param albumId The id of the selected album.
   * @return The album with the given albumId or null if the album does not exist
   * @throws DatabaseErrorException If there is an error reading from the database
   */
  @NonNull
  Optional<Album> getAlbum(int albumId) throws DatabaseErrorException;
}
