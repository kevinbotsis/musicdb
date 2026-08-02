package edu.rit.cs.data.daos.songcollection;

import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.album.Album;
import edu.rit.cs.model.song.Song;
import edu.rit.cs.model.songcollection.SongCollection;
import java.util.List;
import lombok.NonNull;

/**
 * Interface defining operations for adding, retrieving, and deleting songs and song collections.
 *
 * @author Kevin Botsis
 */
public interface CollectionAddDao {

  /**
   * Retrieves all songs in the given song collection.
   *
   * @param playlist The song collection.
   * @return An array of Song objects.
   * @throws DatabaseErrorException If there is a database error.
   */
  @NonNull
  List<Song> getPlaylist(@NonNull SongCollection playlist) throws DatabaseErrorException;

  /**
   * Returns the number of songs in the given collection.
   *
   * @param songCollection The song collection.
   * @return The count of songs.
   * @throws DatabaseErrorException If there is a database error.
   */
  int getSongCollectionLength(@NonNull SongCollection songCollection) throws DatabaseErrorException;

  /**
   * Returns the total playtime of the collection in minutes.
   *
   * @param playlist The song collection.
   * @return Total playtime in minutes.
   * @throws DatabaseErrorException If there is a database error.
   */
  int getTotalPlayTime(@NonNull SongCollection playlist) throws DatabaseErrorException;

  /**
   * Adds a song to the specified collection.
   *
   * @param songCollection The target collection.
   * @param song The song to add.
   * @return True if the song was added successfully, false otherwise.
   * @throws DatabaseErrorException If there is a database error.
   */
  boolean addSong(@NonNull SongCollection songCollection, @NonNull Song song)
      throws DatabaseErrorException;

  /**
   * Deletes a song from the specified collection.
   *
   * @param songCollection The collection to modify.
   * @param song The song to delete.
   * @return True if the song was deleted, false otherwise.
   * @throws DatabaseErrorException If there is a database error.
   */
  boolean deleteSong(@NonNull SongCollection songCollection, @NonNull Song song)
      throws DatabaseErrorException;

  /**
   * Add an entire album into the collection.
   *
   * @param songCollection The collection the album should be added to.
   * @param album The album that is to be added.
   * @return True if it gets added, false otherwise.
   * @throws DatabaseErrorException If there is a database error.
   */
  boolean addAlbum(@NonNull SongCollection songCollection, @NonNull Album album)
      throws DatabaseErrorException;

  /**
   * Delete an entire album from a collection.
   *
   * @param songCollection The collection the album should be deleted from.
   * @param album The album to be deleted.
   * @return True if it gets deleted, false otherwise.
   * @throws DatabaseErrorException If there is a database error.
   */
  boolean deleteAlbum(@NonNull SongCollection songCollection, @NonNull Album album)
      throws DatabaseErrorException;

  /**
   * Deletes the entire song collection from the database.
   *
   * @param songCollection The collection to delete.
   * @return True if deletion succeeded, false otherwise.
   * @throws DatabaseErrorException If there is a database error.
   */
  boolean deleteSongCollection(@NonNull SongCollection songCollection)
      throws DatabaseErrorException;
}
